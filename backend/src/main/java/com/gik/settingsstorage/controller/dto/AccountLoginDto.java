package com.gik.settingsstorage.controller.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AccountLoginDto {
	String login;
	String password;
}
