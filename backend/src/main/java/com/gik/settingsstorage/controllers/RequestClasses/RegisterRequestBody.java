package com.gik.settingsstorage.controllers.RequestClasses;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class RegisterRequestBody {
	String email;
	String login;
	String password;
}
