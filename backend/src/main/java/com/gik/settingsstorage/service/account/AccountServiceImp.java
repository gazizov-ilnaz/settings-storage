package com.gik.settingsstorage.service.account;

import com.gik.settingsstorage.entity.Account;
import com.gik.settingsstorage.entity.User;
import com.gik.settingsstorage.enums.UserRole;
import com.gik.settingsstorage.repository.AccountRepository;
import com.gik.settingsstorage.service.user.UserService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

@Service
public class AccountServiceImp implements AccountService {
    private final AccountRepository accountRepository;
    private final UserService userService;

    @Autowired
    public AccountServiceImp(AccountRepository accountRepository, UserService userService) {
        this.accountRepository = accountRepository;
        this.userService = userService;
    }

    @Override
    @Transactional
    public Account findByLogin(String login) {
        return accountRepository
                .findAccountByLoginIgnoreCase(login)
                .orElseThrow(() -> new UsernameNotFoundException("Login not found"));
    }

    @Override
    @Transactional
    public Account findByLoginAndPassword(String login, String password) throws Exception {
        Account account = findByLogin(login);
        boolean passwordMatches = passwordEncoder().matches(password, account.getPassword());

        if (!passwordMatches) {
            throw new Exception("Incorrect password");
        }

        return account;
    }

    @Override
    @Transactional
    public Account getCurrentAccount() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return (Account) Objects.requireNonNull(authentication).getPrincipal();
    }

    @Override
    @Transactional
    public Account saveAccount(Account account) throws Exception {
        if (accountRepository.existsAccountByLogin(account.getLogin())) {
           throw new Exception("Login already used");
        }

        if (accountRepository.existsAccountByEmail(account.getEmail())) {
            throw new Exception("Email already used");
        }

        String password = account.getPassword();
        String newPassword = passwordEncoder().encode(password);

        account.setPassword(newPassword);
        accountRepository.save(account);

        Account newAccount = findByLogin(account.getLogin());
        User user = new User(newAccount);
        userService.saveUser(user);

        return newAccount;
    }

    @Override
    @Transactional
    public void updateAccount(Account account) {
        String password = account.getPassword();
        String newPassword = passwordEncoder().encode(password);

        account.setPassword(newPassword);
        accountRepository.save(account);

        Account findedAccount = findByLogin(account.getLogin());
        userService.saveUser(new User(findedAccount));
    }

    @Override
    @Transactional
    public void deleteAccount(int id) throws Exception {
        Account currentAccount = getCurrentAccount();

        if (currentAccount.getRole() != UserRole.ADMIN){
            throw new Exception("Only users with ADMIN role have right to delete users");
        }

        if (!accountRepository.existsById(id)) {
            throw new EntityNotFoundException("Account with id=" + id + " not found.");
        }

        userService.deleteUser(id);
        accountRepository.deleteById(id);
    }

    private PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }
}