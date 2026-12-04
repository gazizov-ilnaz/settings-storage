package com.gik.settingsstorage.support;

import com.gik.settingsstorage.entity.Account;
import com.gik.settingsstorage.entity.Application;
import com.gik.settingsstorage.entity.Setting;
import com.gik.settingsstorage.entity.User;
import com.gik.settingsstorage.enums.UserRole;

public final class TestDataFactory {

    private TestDataFactory() {
    }

    public static Account account(int id, String login, UserRole role) {
        Account account = new Account(login + "@example.com", login, "{noop}password", role);
        account.setId(id);
        account.setActive(true);
        return account;
    }

    public static Account account(String email, String login, String password, UserRole role) {
        Account account = new Account(email, login, password, role);
        account.setActive(true);
        return account;
    }

    public static User user(Account account, String firstName, String lastName) {
        User user = new User(firstName, lastName, account);
        user.setId(account.getId());
        account.setUser(user);
        return user;
    }

    public static Application application(int id, String name, User user) {
        Application application = new Application();
        application.setId(id);
        application.setName(name);
        application.setUser(user);
        application.setActive(true);
        return application;
    }

    public static Setting setting(int id, String name, String value, Application application) {
        Setting setting = new Setting(name, value, application);
        setting.setId(id);
        setting.setActive(true);
        return setting;
    }
}
