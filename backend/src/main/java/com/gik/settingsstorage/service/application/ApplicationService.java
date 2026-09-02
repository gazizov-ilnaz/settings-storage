package com.gik.settingsstorage.service.application;

import com.gik.settingsstorage.controller.dto.ApplicationSaveDto;
import com.gik.settingsstorage.controller.dto.ApplicationUpdateDto;
import com.gik.settingsstorage.entity.Application;

import java.util.List;

public interface ApplicationService {
    Application getApplication(int id);

    List<Application> getApplications();

    void saveApplication(ApplicationSaveDto application);

    void updateApplication(ApplicationUpdateDto application);

    void deleteApplication(int id);
}
