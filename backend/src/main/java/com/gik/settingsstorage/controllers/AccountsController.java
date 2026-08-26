package com.gik.settingsstorage.controllers;

import com.gik.settingsstorage.controllers.RequestClasses.AuthRequestBody;
import com.gik.settingsstorage.controllers.RequestClasses.RegisterRequestBody;
import com.gik.settingsstorage.controllers.RequestClasses.Token;
import com.gik.settingsstorage.controllers.RequestClasses.UserDTO;
import com.gik.settingsstorage.entities.Account;
import com.gik.settingsstorage.enums.UserRole;
import com.gik.settingsstorage.security.JwtProvider;
import com.gik.settingsstorage.service.account.AccountService;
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
    public ResponseEntity<UserDTO> getCurrentUser() throws Exception {
        Account currentAccount = accountService.getCurrentAccount();

        if (currentAccount == null) {
            throw new Exception("no user");
        }

        UserDTO user = new UserDTO(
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
    public ResponseEntity<Token> register(@RequestBody RegisterRequestBody data) throws Exception {
        Account account = new Account(
                data.getEmail(),
                data.getLogin(),
                data.getPassword(),
                UserRole.USER
        );
        Account newAccount = accountService.saveAccount(account);
        Token token = new Token(jwtProvider.generateToken(newAccount.getLogin()));

        return ResponseEntity.ok(token);
    }

    @PostMapping("/login")
    public ResponseEntity<Token> login(@RequestBody AuthRequestBody data) throws Exception {
        Account account = accountService.findByLoginAndPassword(
                data.getLogin(),
                data.getPassword()
        );
        Token token = new Token(jwtProvider.generateToken(account.getLogin()));

        return ResponseEntity.ok(token);
    }

    @PutMapping
    public ResponseEntity updateAccount(@RequestBody Account account) {
        accountService.updateAccount(account);

        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity deleteAccount(@PathVariable int id) throws Exception {
        accountService.deleteAccount(id);

        return ResponseEntity.ok().build();
    }
}
