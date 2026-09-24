package com.gik.settingsstorage.service.account;

import com.gik.settingsstorage.controller.dto.AccountLoginDto;
import com.gik.settingsstorage.controller.dto.AccountRegisterDto;
import com.gik.settingsstorage.controller.dto.AccountUpdateDto;
import com.gik.settingsstorage.controller.dto.TokenDto;
import com.gik.settingsstorage.entity.Account;

public interface AccountService {
    Account findById(int id);

    Account findByLogin(String login);

    TokenDto findByLoginAndPassword(AccountLoginDto data);

    TokenDto saveAccount(AccountRegisterDto data);

    void updateAccount(AccountUpdateDto data);

    void deactivateCurrentAccount();

    void deactivateAccount(int id);

    Account getCurrentAccount();

    void isModifiableForCurrentAccountOnly(int accountId, String errorText);

    void isCurrentAccountAdmin(String errorText);
}