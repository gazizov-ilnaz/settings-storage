package com.gik.settingsstorage.controller.dto;

import com.gik.settingsstorage.entity.User;
import com.gik.settingsstorage.enums.UserRole;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UserDto {
	private int id;
	private String login;
	private String email;
	private UserRole role;
	private String firstName;
	private String lastName;

	public static UserDto toDto(User user) {
		if (user == null) {
			return null;
		}

		return new UserDto(
				user.getId(),
				user.getAccount().getLogin(),
				user.getAccount().getEmail(),
				user.getAccount().getRole(),
				user.getFirstName(),
				user.getLastName()
		);
	}
}

