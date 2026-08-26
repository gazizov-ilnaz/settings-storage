package com.gik.settingsstorage.controllers;

import com.gik.settingsstorage.controllers.RequestClasses.SaveApplicationBody;
import com.gik.settingsstorage.controllers.RequestClasses.UpdateApplicationBody;
import com.gik.settingsstorage.entities.Application;
import com.gik.settingsstorage.service.application.ApplicationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/applications")
public class ApplicationsController {
    private static final Logger log = LoggerFactory.getLogger(UsersController.class);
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
    public ResponseEntity<String> saveApplication(@RequestBody SaveApplicationBody application) {
        log.info("save application");
        applicationService.saveApplication(application);

//        HttpHeaders headers = new HttpHeaders();
//        headers.add("Content-Type", "application/json; charset=utf-8");
//        return new ResponseEntity<>("", headers, HttpStatus.OK);

        return ResponseEntity.noContent().build();
    }

    @PutMapping()
    public ResponseEntity<Void> updateApplication(@RequestBody UpdateApplicationBody application) {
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
