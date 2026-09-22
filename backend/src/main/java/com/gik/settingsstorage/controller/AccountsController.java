package com.gik.settingsstorage.controller;

import com.gik.settingsstorage.controller.dto.AccountLoginDto;
import com.gik.settingsstorage.controller.dto.AccountRegisterDto;
import com.gik.settingsstorage.controller.dto.AccountUpdateDto;
import com.gik.settingsstorage.controller.dto.TokenDto;
import com.gik.settingsstorage.service.account.AccountService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("api/accounts")
public class AccountsController {
    private final AccountService accountService;

    @Autowired
    public AccountsController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping("/login")
    public ResponseEntity<TokenDto> login(@Valid @RequestBody AccountLoginDto data) throws Exception {
        TokenDto tokenDto = accountService.findByLoginAndPassword(data);
        return ResponseEntity.ok(tokenDto);
    }

    @PostMapping("/register")
    public ResponseEntity<TokenDto> register(@Valid @RequestBody AccountRegisterDto data) {
        TokenDto tokenDto = accountService.saveAccount(data);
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
