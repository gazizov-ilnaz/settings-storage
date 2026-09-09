package com.gik.settingsstorage.controller.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AccountRegisterDto {
	@NotBlank(message = "Email is required")
	@Size(min = 2, max = 255, message = "Email length must be between 2 and 255 characters")
	String email;

	@NotBlank(message = "Login is required")
	@Size(min = 2, max = 255, message = "Login length must be between 2 and 255 characters")
	String login;

	@NotBlank(message = "Password is required")
	@Size(min = 2, max = 255, message = "Password length must be between 2 and 255 characters")
	String password;
}
