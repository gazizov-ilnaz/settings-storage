package com.gik.settingsstorage.repository;

import com.gik.settingsstorage.entities.Setting;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SettingsRepository extends JpaRepository<Setting, Integer> {
    Optional<List<Setting>> getSettingsByApplicationId(int applicationId);

    Optional<Setting> getSettingById(int id);
}

