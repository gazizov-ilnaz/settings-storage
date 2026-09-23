package com.gik.settingsstorage.repository;

import com.gik.settingsstorage.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AccountRepository extends JpaRepository<Account, Integer> {
    Optional<Account> findAccountByLoginIgnoreCase(String login);

    boolean existsAccountByLoginIgnoreCase(String login);

    boolean existsAccountByEmailIgnoreCase(String email);
}

