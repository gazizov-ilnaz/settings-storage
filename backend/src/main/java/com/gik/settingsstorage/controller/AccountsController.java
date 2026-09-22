package com.gik.settingsstorage.controller;

import com.gik.settingsstorage.controller.dto.AccountLoginDto;
import com.gik.settingsstorage.controller.dto.AccountRegisterDto;
import com.gik.settingsstorage.controller.dto.AccountUpdateDto;
import com.gik.settingsstorage.controller.dto.TokenDto;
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

    @PostMapping("/login")
    public ResponseEntity<TokenDto> login(@Valid @RequestBody AccountLoginDto data) throws Exception {
        Account account = accountService.findByLoginAndPassword(
                data.getLogin(),
                data.getPassword()
        );
        TokenDto tokenDto = new TokenDto(jwtProvider.generateToken(account.getLogin()));

        return ResponseEntity.ok(tokenDto);
    }

    @PostMapping("/register")
    public ResponseEntity<TokenDto> register(@Valid @RequestBody AccountRegisterDto data) {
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

    @PutMapping
    public ResponseEntity<Void> updateAccount(@Valid @RequestBody AccountUpdateDto data) {
        accountService.updateAccount(data);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping
    public ResponseEntity<Void> deleteCurrentAccount() {
        accountService.deleteCurrentAccount();
        return ResponseEntity.noContent().build();
    }
}
