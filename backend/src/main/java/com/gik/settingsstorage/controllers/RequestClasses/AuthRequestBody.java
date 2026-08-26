package com.gik.settingsstorage.controllers.RequestClasses;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AuthRequestBody {
	String login;
	String password;
}
