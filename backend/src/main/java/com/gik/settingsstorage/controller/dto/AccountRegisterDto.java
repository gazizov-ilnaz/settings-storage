package com.gik.settingsstorage.controller.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AccountRegisterDto {
	String email;
	String login;
	String password;
}
