package com.gik.settingsstorage.repository;

import com.gik.settingsstorage.entities.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AccountRepository extends JpaRepository<Account, Integer> {
    Optional<Account> findAccountByLoginIgnoreCase(String login);

    boolean existsAccountByLogin(String login);

    boolean existsAccountByEmail(String email);
}

