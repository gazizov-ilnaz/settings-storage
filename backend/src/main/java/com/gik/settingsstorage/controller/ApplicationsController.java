package com.gik.settingsstorage.controller;

import com.gik.settingsstorage.controller.dto.ApplicationSaveDto;
import com.gik.settingsstorage.controller.dto.ApplicationUpdateDto;
import com.gik.settingsstorage.entity.Application;
import com.gik.settingsstorage.service.application.ApplicationService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/applications")
public class ApplicationsController {
    private static final Logger log = LoggerFactory.getLogger(ApplicationsController.class);
    private final ApplicationService applicationService;

    @Autowired
    public ApplicationsController(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Application> getApplication(@PathVariable int id) {
        log.info("get application by id");
        Application application = applicationService.getApplication(id);
        return ResponseEntity.ok(application);
    }

    @GetMapping
    public ResponseEntity<List<Application>> getApplication() {
        log.info("get all applications");
        List<Application> applications = applicationService.getApplications();
        return ResponseEntity.ok(applications);
    }

    @PostMapping()
    public ResponseEntity<String> saveApplication(@Valid @RequestBody ApplicationSaveDto data) {
        log.info("save application");
        applicationService.saveApplication(data);
        return ResponseEntity.noContent().build();
    }

    @PutMapping()
    public ResponseEntity<Void> updateApplication(@Valid @RequestBody ApplicationUpdateDto application) {
        log.info("update application");
        applicationService.updateApplication(application);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteApplication(@PathVariable int id) {
        log.info("delete application");
        applicationService.deleteApplication(id);
        return ResponseEntity.noContent().build();
    }
}
