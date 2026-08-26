package com.gik.settingsstorage.service.application;

import com.gik.settingsstorage.controllers.RequestClasses.SaveApplicationBody;
import com.gik.settingsstorage.controllers.RequestClasses.UpdateApplicationBody;
import com.gik.settingsstorage.entities.Application;

import java.util.List;

public interface ApplicationService {
    Application getApplication(int id);

    List<Application> getApplications();

    void saveApplication(SaveApplicationBody application);

    void updateApplication(UpdateApplicationBody application);

    void deleteApplication(int id);
}
