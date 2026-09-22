package com.gik.settingsstorage.service.account;

import com.gik.settingsstorage.controller.dto.AccountUpdateDto;
import com.gik.settingsstorage.entity.Account;

public interface AccountService {
    Account findById(int id);

    Account findByLogin(String login);

    Account findByLoginAndPassword(String login, String password) throws Exception;

    Account saveAccount(Account account);

    void updateAccount(AccountUpdateDto data);

    void deleteCurrentAccount();

    Account getCurrentAccount();

    void isModifiableForCurrentAccountOnly(int accountId, String errorText);

    void isCurrentAccountAdmin(String errorText);
}