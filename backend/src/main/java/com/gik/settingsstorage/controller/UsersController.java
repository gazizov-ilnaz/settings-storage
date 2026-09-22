package com.gik.settingsstorage.controller;

import com.gik.settingsstorage.controller.dto.UserDto;
import com.gik.settingsstorage.controller.dto.UserUpdateDto;
import com.gik.settingsstorage.entity.Account;
import com.gik.settingsstorage.entity.User;
import com.gik.settingsstorage.service.account.AccountService;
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
	private final AccountService accountService;

	@Autowired
	public UsersController(UserService userService, AccountService accountService) {
		this.userService = userService;
		this.accountService = accountService;
	}

	@GetMapping("/me")
	public ResponseEntity<UserDto> getCurrentUser() {
		Account currentAccount = accountService.getCurrentAccount();
		UserDto user = new UserDto(
				currentAccount.getId(),
				currentAccount.getLogin(),
				currentAccount.getEmail(),
				currentAccount.getRole(),
				currentAccount.getUser().getFirstName(),
				currentAccount.getUser().getLastName()
		);

		return ResponseEntity.ok(user);
	}

	@GetMapping
	public ResponseEntity<List<UserDto>> getUsers() {
		log.info("get all users");
		List<UserDto> users = userService.getUsers();
		return ResponseEntity.ok(users);
	}

	@GetMapping("/{id}")
	public ResponseEntity<User> getById(@PathVariable int id) {
		log.info("get user by id");
		User user = userService.getById(id);
		return ResponseEntity.ok(user);
	}

	@GetMapping("/find")
	public ResponseEntity<User> getByName(@RequestParam(name = "name") String name) {
		log.info("get user by name");
		User user = userService.getByName(name);
		return ResponseEntity.ok(user);
	}

	@PutMapping
	public ResponseEntity<User> updateUser(@Valid @RequestBody UserUpdateDto data) {
		log.info("update user");

		accountService.isModifiableForCurrentAccountOnly(data.getId(), "You can update only your User");

		User updatedUser = userService.updateUser(data);
		return ResponseEntity.ok(updatedUser);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteUser(@PathVariable int id) {
		log.info("delete user");

		accountService.isCurrentAccountAdmin("Only ADMIN have right to delete User");

		userService.deleteUser(id);
		return ResponseEntity.noContent().build();
	}
}