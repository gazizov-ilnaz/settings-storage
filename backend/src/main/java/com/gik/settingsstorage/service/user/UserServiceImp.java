package com.gik.settingsstorage.service.user;

import com.gik.settingsstorage.aspect.LogExecutionTime;
import com.gik.settingsstorage.controller.dto.UserDto;
import com.gik.settingsstorage.entity.User;
import com.gik.settingsstorage.repository.UserRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.PersistenceContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserServiceImp implements UserService {
    private final UserRepository userRepository;

    @PersistenceContext
    private EntityManager entityManager;

    @Autowired
    public UserServiceImp(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	@Override
    @Transactional
    public List<UserDto> getUsers() {
        return userRepository.findAll().stream()
                .map(user -> new UserDto(
                        user.getId(),
                        user.getAccount().getLogin(),
                        user.getAccount().getEmail(),
                        user.getAccount().getRole(),
                        user.getFirstName(),
                        user.getLastName()
                ))
                .toList();
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public User getById(int id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("can't find user with such id"));
    }

    @Override
    @Transactional
    public User getByName(String name) {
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
    public User updateUser(User user) {
        userRepository.save(user);
        return getById(user.getId());
    }

    @Override
    @Transactional
    public void deleteUser(int id) {
        if (!userRepository.existsById(id)) {
            throw new EntityNotFoundException("User with id=" + id + " not found.");
        }

        userRepository.deleteById(id);
    }

}
