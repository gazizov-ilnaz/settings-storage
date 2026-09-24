package com.gik.settingsstorage.repository;

import com.gik.settingsstorage.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Integer> {
    Optional<User> findUserByFirstName(String name);

    List<User> findAllByAccount_Active(boolean accountActive);
}

