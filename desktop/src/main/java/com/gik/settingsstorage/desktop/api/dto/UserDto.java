package com.gik.settingsstorage.desktop.api.dto;

public record UserDto(int id, String login, String email, String role, String firstName, String lastName) {

    public boolean isAdmin() {
        return "ADMIN".equalsIgnoreCase(role);
    }

    public String displayName() {
        String name = ((firstName == null ? "" : firstName) + " "
                + (lastName == null ? "" : lastName)).trim();
        return name.isEmpty() ? login : name;
    }
}
