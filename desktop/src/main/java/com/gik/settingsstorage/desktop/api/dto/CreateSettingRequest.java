package com.gik.settingsstorage.desktop.api.dto;

public record CreateSettingRequest(int applicationId, String name, String value) {
}
