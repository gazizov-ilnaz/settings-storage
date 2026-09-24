package com.gik.settingsstorage.repository;

import com.gik.settingsstorage.entity.Setting;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SettingsRepository extends JpaRepository<Setting, Integer> {
    List<Setting> findAllByApplication_IdAndActiveTrue(int applicationId);

    Optional<Setting> findByIdAndActiveTrue(int id);
}

