package com.gik.settingsstorage.service.application;

import com.gik.settingsstorage.controller.dto.ApplicationSaveDto;
import com.gik.settingsstorage.controller.dto.ApplicationUpdateDto;
import com.gik.settingsstorage.entity.Account;
import com.gik.settingsstorage.entity.Application;
import com.gik.settingsstorage.repository.ApplicationRepository;
import com.gik.settingsstorage.service.account.AccountService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ApplicationServiceImp implements ApplicationService {
    private final ApplicationRepository applicationRepository;
    private final AccountService accountService;

    @Autowired
	public ApplicationServiceImp(ApplicationRepository applicationRepository, AccountService accountService) {
		this.applicationRepository = applicationRepository;
		this.accountService = accountService;
	}

    @Override
    @Transactional
    public Application getApplication(int id) {
        return applicationRepository.getApplicationById(id)
                .orElseThrow(() -> new IllegalArgumentException("Application not found"));
    }

    @Override
    @Transactional
    public List<Application> getApplications() {
        Account currentAccount = accountService.getCurrentAccount();
        List<Application> applications = applicationRepository.findAll();

		return applications.stream()
				.filter(application -> application.getUser().getId() == currentAccount.getId())
				.collect(Collectors.toList());
	}

    @Override
    @Transactional
    public void saveApplication(ApplicationSaveDto data) {
		Account currentAccount = accountService.getCurrentAccount();
        Application newApplication = new Application();

		newApplication.setName(data.getName());
		newApplication.setUser(currentAccount.getUser());

        applicationRepository.save(newApplication);
    }

    @Override
    @Transactional
    public void updateApplication(ApplicationUpdateDto data) {
        Application application = getApplication(data.getId());
        application.setName(data.getName());
        applicationRepository.save(application);
    }

    @Override
    @Transactional
    public void deleteApplication(int id) {
		if (!applicationRepository.existsById(id)) {
			throw new EntityNotFoundException("Application with id=" + id + " not found.");
		}

        applicationRepository.deleteById(id);
    }
}
