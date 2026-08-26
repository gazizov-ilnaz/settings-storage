package com.gik.settingsstorage.controllers;

import com.gik.settingsstorage.controllers.RequestClasses.UpdateUserBody;
import com.gik.settingsstorage.entities.User;
import com.gik.settingsstorage.service.user.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/users")
public class UsersController {
	private static final Logger log = LoggerFactory.getLogger(UsersController.class);
	private final UserService userServiceInterface;

	@Autowired
	public UsersController(UserService userServiceInterface) {
		this.userServiceInterface = userServiceInterface;
	}

	@GetMapping
	public List<User> getUsers() {
		log.info("get all users");
		return userServiceInterface.getUsers();
	}

	@GetMapping("/{id}")
	public ResponseEntity<User> getById(@PathVariable int id) {
		log.info("get user by id");
		User user = userServiceInterface.getById(id);

		return ResponseEntity.ok(user);
	}

	@GetMapping("/find")
	public ResponseEntity<User> getByName(@RequestParam(name = "name") String name) {
		log.info("get user by name");
		User user = userServiceInterface.getByName(name);

		return ResponseEntity.ok(user);
	}

	@PostMapping
	public ResponseEntity<User> saveUser(@RequestBody User user) {
		log.info("save new user");
		userServiceInterface.saveUser(user);

		return ResponseEntity.ok().build();
	}

	@PutMapping
	public ResponseEntity<User> updateUser(@RequestBody UpdateUserBody userData) {
		log.info("update user");
		User user = userServiceInterface.getById(userData.getId());
		user.setFirstName(userData.getFirstName());
		user.setLastName(userData.getLastName());

        User updatedUser = userServiceInterface.updateUser(user);

		return ResponseEntity.ok(updatedUser);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity deleteUser(@PathVariable int id) {
		log.info("delete user");
		userServiceInterface.deleteUser(id);

		return ResponseEntity.ok().build();
	}
}