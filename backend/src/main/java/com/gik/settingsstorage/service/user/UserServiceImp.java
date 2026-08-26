package com.gik.settingsstorage.service.user;

import com.gik.settingsstorage.aspect.LogExecutionTime;
import com.gik.settingsstorage.entities.User;
import com.gik.settingsstorage.repository.UserRepository;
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

    @PersistenceContext
    private EntityManager entityManager;

    @Autowired
    public UserServiceImp(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	@Override
    @Transactional
    public List<User> getUsers() {
        return userRepository.findAll();
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public User getById(int id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("no id"));
    }

    @Override
    @Transactional
    public User getByName(String name) {
        return userRepository.findUserByFirstName(name)
                .orElseThrow(() -> new IllegalArgumentException("no name"));
    }

    @LogExecutionTime
    @Override
    @Transactional
    public void saveUser(User user) {
//        entityManager.persist(setting);

        userRepository.save(user);

//        Game g = entityManager.find(Game.class, 4);
//        entityManager.remove(g);

//        entityManager.createQuery("SELECT name FROM Player WHERE id = 1");
//        entityManager.createNativeQuery("INSERT INTO player (id, name) VALUES (?, ?)")
//                .setParameter(1, player.getId())
//                .setParameter(2, player.getName())
//                .executeUpdate();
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
        User user = getById(id);
        userRepository.delete(user);
    }

}
