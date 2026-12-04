package com.gik.settingsstorage.controller.dto;

import com.gik.settingsstorage.enums.UserRole;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DtoValidationTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    private Set<String> messages(Object dto) {
        return validator.validate(dto).stream()
                .map(ConstraintViolation::getMessage)
                .collect(Collectors.toSet());
    }

    @Test
    void accountRegisterAcceptsValidData() {
        assertTrue(messages(new AccountRegisterDto("john@example.com", "john", "secret")).isEmpty());
    }

    @Test
    void accountRegisterRejectsInvalidEmail() {
        assertTrue(messages(new AccountRegisterDto("not-an-email", "john", "secret"))
                .contains("Invalid Email"));
    }

    @Test
    void accountRegisterRejectsShortLogin() {
        assertTrue(messages(new AccountRegisterDto("john@example.com", "j", "secret"))
                .contains("Login length must be between 2 and 255 characters"));
    }

    @Test
    void accountRegisterRejectsBlankPassword() {
        assertTrue(messages(new AccountRegisterDto("john@example.com", "john", " "))
                .contains("Password is required"));
    }

    @Test
    void accountLoginRejectsBlankLogin() {
        assertTrue(messages(new AccountLoginDto("", "secret")).contains("Login is required"));
    }

    @Test
    void accountLoginRejectsShortPassword() {
        assertTrue(messages(new AccountLoginDto("john", "x"))
                .contains("Password length must be between 2 and 255 characters"));
    }

    @Test
    void applicationSaveRejectsBlankName() {
        assertTrue(messages(new ApplicationSaveDto(" ")).contains("Application name is required"));
    }

    @Test
    void applicationSaveRejectsShortName() {
        assertTrue(messages(new ApplicationSaveDto("a"))
                .contains("Application name length must be between 2 and 255 characters"));
    }

    @Test
    void applicationUpdateRejectsBlankName() {
        assertTrue(messages(new ApplicationUpdateDto(1, "")).contains("Application name is required"));
    }

    @Test
    void settingSaveAcceptsValidData() {
        assertTrue(messages(new SettingSaveDto(1, "theme", "dark")).isEmpty());
    }

    @Test
    void settingSaveRejectsBlankNameAndValue() {
        Set<String> messages = messages(new SettingSaveDto(1, "", ""));

        assertTrue(messages.contains("Setting name is required"));
    }

    @Test
    void settingUpdateRejectsBlankValue() {
        assertTrue(messages(new SettingUpdateDto(1, "theme", " ")).contains("Setting value length must be between 2 and 255 characters"));
    }

    @Test
    void userUpdateRejectsBlankFirstName() {
        assertTrue(messages(new UserUpdateDto(1, "", "Doe")).contains("FirstName is required"));
    }

    @Test
    void accountUpdateAcceptsValidData() {
        assertTrue(messages(new AccountUpdateDto(1, "john@example.com", "john", "secret", UserRole.USER)).isEmpty());
    }

    @Test
    void accountUpdateRejectsInvalidEmailAndMissingRole() {
        Set<String> messages = messages(new AccountUpdateDto(1, "bad", "john", "secret", null));

        assertTrue(messages.contains("Invalid Email"));
        assertTrue(messages.contains("Role is required"));
    }
}
