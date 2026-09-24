package com.gik.settingsstorage.service.account;

import com.gik.settingsstorage.controller.dto.AccountLoginDto;
import com.gik.settingsstorage.controller.dto.AccountRegisterDto;
import com.gik.settingsstorage.controller.dto.AccountUpdateDto;
import com.gik.settingsstorage.controller.dto.TokenDto;
import com.gik.settingsstorage.entity.Account;
import com.gik.settingsstorage.entity.User;
import com.gik.settingsstorage.enums.UserRole;
import com.gik.settingsstorage.exception.DuplicateAccountException;
import com.gik.settingsstorage.exception.InvalidCredentialsException;
import com.gik.settingsstorage.repository.AccountRepository;
import com.gik.settingsstorage.repository.UserRepository;
import com.gik.settingsstorage.security.JwtProvider;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccountServiceImp implements AccountService {
    private final AccountRepository accountRepository;
    private final UserRepository userRepository;
    private final JwtProvider jwtProvider;

    @Autowired
    public AccountServiceImp(AccountRepository accountRepository, UserRepository userRepository, JwtProvider jwtProvider) {
        this.accountRepository = accountRepository;
		this.userRepository = userRepository;
		this.jwtProvider = jwtProvider;
	}

    @Override
    @Transactional
    public Account findById(int id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Account not found"));
    }

    @Override
    @Transactional
    public Account findByLogin(String login) {
        Account account = accountRepository
                .findAccountByLoginIgnoreCase(login)
                .orElseThrow(() -> new UsernameNotFoundException("Login not found"));

        if (!account.isActive()) {
            throw new UsernameNotFoundException("Login not found");
        }

        return account;
    }

    @Override
    @Transactional
    public TokenDto findByLoginAndPassword(AccountLoginDto data) {
        Account account = accountRepository.findAccountByLoginIgnoreCase(data.getLogin()).orElse(null);

        if (account == null || !account.isActive()) {
            throw new InvalidCredentialsException("Invalid login or password");
        }

        if (!passwordEncoder().matches(data.getPassword(), account.getPassword())) {
            throw new InvalidCredentialsException("Invalid login or password");
        }

        return new TokenDto(jwtProvider.generateToken(account.getLogin()));
    }

    @Override
    @Transactional
    public TokenDto saveAccount(AccountRegisterDto data) {
        if (accountRepository.existsAccountByLoginIgnoreCase(data.getLogin())) {
            throw new DuplicateAccountException("Login already used");
        }

        if (accountRepository.existsAccountByEmailIgnoreCase(data.getEmail())) {
            throw new DuplicateAccountException("Email already used");
        }

        Account account = new Account(
                data.getEmail(),
                data.getLogin(),
                passwordEncoder().encode(data.getPassword()),
                UserRole.USER
        );

        Account savedAccount = accountRepository.saveAndFlush(account);

        userRepository.save(new User(
                savedAccount.getLogin(),
                savedAccount.getLogin(),
                savedAccount
        ));

		return new TokenDto(jwtProvider.generateToken(savedAccount.getLogin()));
    }

    @Override
    @Transactional
    public void updateAccount(AccountUpdateDto data) {
        isModifiableForCurrentAccountOnly(data.getId(), "You can update only your Account");

        Account account = findById(data.getId());

        account.setEmail(data.getEmail());
        account.setLogin(data.getLogin());
        account.setPassword(passwordEncoder().encode(data.getPassword()));

        accountRepository.save(account);
    }

    @Override
    @Transactional
    public void deactivateCurrentAccount() {
        deactivateAccount(getCurrentAccount().getId());
    }

    @Override
    @Transactional
    public void deactivateAccount(int id) {
        Account account = findById(id);

        account.setActive(false);
        accountRepository.save(account);
    }

    @Override
    @Transactional
    public Account getCurrentAccount() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !(authentication.getPrincipal() instanceof Account account)) {
            throw new AccessDeniedException("No authenticated account");
        }

        return account;
    }

    @Override
    @Transactional
    public void isModifiableForCurrentAccountOnly(int accountId, String errorText) {
        Account currentAccount = getCurrentAccount();

        if (accountId != currentAccount.getId()) {
            throw new AccessDeniedException(errorText.isEmpty() ? "You cannot modify data" : errorText);
        }
    }

    @Transactional
    public void isCurrentAccountAdmin(String errorText) {
        Account currentAccount = getCurrentAccount();

        if (currentAccount.getRole() != UserRole.ADMIN) {
            throw new AccessDeniedException(errorText.isEmpty() ? "You cannot modify data" : errorText);
        }
    }

    private PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }
}