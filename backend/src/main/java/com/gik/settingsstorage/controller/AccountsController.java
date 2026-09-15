package com.gik.settingsstorage.controller;

import com.gik.settingsstorage.controller.dto.AccountLoginDto;
import com.gik.settingsstorage.controller.dto.AccountRegisterDto;
import com.gik.settingsstorage.controller.dto.TokenDto;
import com.gik.settingsstorage.controller.dto.UserDto;
import com.gik.settingsstorage.entity.Account;
import com.gik.settingsstorage.enums.UserRole;
import com.gik.settingsstorage.security.JwtProvider;
import com.gik.settingsstorage.service.account.AccountService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("api/accounts")
public class AccountsController {
    private final AccountService accountService;
    private final JwtProvider jwtProvider;

    @Autowired
    public AccountsController(AccountService accountService, JwtProvider jwtProvider) {
        this.accountService = accountService;
        this.jwtProvider = jwtProvider;
    }

    @GetMapping("/me")
    public ResponseEntity<UserDto> getCurrentUser() throws Exception {
        Account currentAccount = accountService.getCurrentAccount();

        if (currentAccount == null) {
            throw new Exception("no user");
        }

        UserDto user = new UserDto(
                currentAccount.getId(),
                currentAccount.getLogin(),
                currentAccount.getEmail(),
                currentAccount.getRole(),
                currentAccount.getUser().getFirstName(),
                currentAccount.getUser().getLastName()
        );

        return ResponseEntity.ok(user);
    }

    @PostMapping("/register")
    public ResponseEntity<TokenDto> register(@Valid @RequestBody AccountRegisterDto data) throws Exception {
        Account account = new Account(
                data.getEmail(),
                data.getLogin(),
                data.getPassword(),
                UserRole.USER
        );
        Account newAccount = accountService.saveAccount(account);
        TokenDto tokenDto = new TokenDto(jwtProvider.generateToken(newAccount.getLogin()));

        return ResponseEntity.ok(tokenDto);
    }

    @PostMapping("/login")
    public ResponseEntity<TokenDto> login(@Valid @RequestBody AccountLoginDto data) throws Exception {
        Account account = accountService.findByLoginAndPassword(
                data.getLogin(),
                data.getPassword()
        );
        TokenDto tokenDto = new TokenDto(jwtProvider.generateToken(account.getLogin()));

        return ResponseEntity.ok(tokenDto);
    }

    @PutMapping
    public ResponseEntity<Void> updateAccount(@RequestBody Account account) {
        accountService.updateAccount(account);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAccount(@PathVariable int id) throws Exception {
        accountService.deleteAccount(id);
        return ResponseEntity.noContent().build();
    }
}
