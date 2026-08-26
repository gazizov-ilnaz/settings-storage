package com.gik.settingsstorage.service.account;

import com.gik.settingsstorage.entities.Account;

public interface AccountService {
    Account findByLogin(String login);

    Account findByLoginAndPassword(String login, String password) throws Exception;

    Account getCurrentAccount();

    Account saveAccount(Account account) throws Exception;

    void updateAccount(Account account);

    void deleteAccount(int id) throws Exception;
}
