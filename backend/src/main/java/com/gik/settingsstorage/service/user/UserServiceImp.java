package com.gik.settingsstorage.service.user;

import com.gik.settingsstorage.aspect.LogExecutionTime;
import com.gik.settingsstorage.controller.dto.UserDto;
import com.gik.settingsstorage.controller.dto.UserUpdateDto;
import com.gik.settingsstorage.entity.User;
import com.gik.settingsstorage.repository.UserRepository;
import com.gik.settingsstorage.service.account.AccountService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserServiceImp implements UserService {
    private final UserRepository userRepository;
    private final AccountService accountService;

    @PersistenceContext
    private EntityManager entityManager;

    @Autowired
    public UserServiceImp(UserRepository userRepository, AccountService accountService) {
		this.userRepository = userRepository;
		this.accountService = accountService;
	}

    @Override
    @Transactional
    public UserDto getCurrentUser() {
        return UserDto.toDto(accountService.getCurrentAccount().getUser());
    }

    @Override
    @Transactional
    public List<UserDto> getUsers() {
        return userRepository.findAll().stream()
                .map(UserDto::toDto)
                .toList();
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public UserDto getUserDtoById(int id) {
        return UserDto.toDto(getUserById(id));
    }

    @Override
    @Transactional
    public UserDto getUserDtoByName(String name) {
        return UserDto.toDto(getUserByName(name));
    }

    @Override
    @Transactional
    public User getUserById(int id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("can't find user with such id"));
    }

    @Override
    @Transactional
    public User getUserByName(String name) {
        return userRepository.findUserByFirstName(name)
                .orElseThrow(() -> new IllegalArgumentException("can't find user with such name"));
    }

    @LogExecutionTime
    @Override
    @Transactional
    public void saveUser(User user) {
        userRepository.save(user);
    }

    @Override
    @Transactional
    public void updateUser(UserUpdateDto data) {
        accountService.isModifiableForCurrentAccountOnly(data.getId(), "You can update only your User");

        User user = getUserById(data.getId());

        user.setFirstName(data.getFirstName());
        user.setLastName(data.getLastName());

		userRepository.save(user);
    }

    @Override
    @Transactional
    public void deleteUser(int id) {
        accountService.isCurrentAccountAdmin("Only ADMIN have right to delete User");

        User user = getUserById(id);

        userRepository.delete(user);
    }
}
