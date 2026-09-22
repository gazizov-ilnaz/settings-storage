package com.gik.settingsstorage.controller;

import com.gik.settingsstorage.controller.dto.UserDto;
import com.gik.settingsstorage.controller.dto.UserUpdateDto;
import com.gik.settingsstorage.service.user.UserService;
import jakarta.validation.Valid;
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
	private final UserService userService;

	@Autowired
	public UsersController(UserService userService) {
		this.userService = userService;
	}

	@GetMapping("/me")
	public ResponseEntity<UserDto> getCurrentUser() {
		UserDto currentUserDto = userService.getCurrentUser();
		return ResponseEntity.ok(currentUserDto);
	}

	@GetMapping
	public ResponseEntity<List<UserDto>> getUsers() {
		log.info("get all users");
		List<UserDto> users = userService.getUsers();

		return ResponseEntity.ok(users);
	}

	@GetMapping("/{id}")
	public ResponseEntity<UserDto> getById(@PathVariable int id) {
		log.info("get user by id");
		UserDto userDto = userService.getUserDtoById(id);

		return ResponseEntity.ok(userDto);
	}

	@GetMapping("/find")
	public ResponseEntity<UserDto> getByName(@RequestParam(name = "name") String name) {
		log.info("get user by name");
		UserDto userDto = userService.getUserDtoByName(name);

		return ResponseEntity.ok(userDto);
	}

	@PutMapping
	public ResponseEntity<Void> updateUser(@Valid @RequestBody UserUpdateDto data) {
		log.info("update user");
		userService.updateUser(data);

		return ResponseEntity.noContent().build();
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteUser(@PathVariable int id) {
		log.info("delete user");
		userService.deleteUser(id);

		return ResponseEntity.noContent().build();
	}
}