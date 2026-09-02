package com.gik.settingsstorage.repository;

import com.gik.settingsstorage.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Integer> {
//    @Query(value = "select user from Users user where user.name = :name")
    Optional<User> findUserByFirstName(String name);
}

