import {makeAutoObservable, runInAction} from "mobx";
import * as applicationsRequests from "@/requests/ApplicationsRequests.ts";
import {RootStore} from "@/stores/rootStore.ts";
import type {Application} from "@/types/Applicaton.ts";
import {Fetcher} from "@/stores/fetcher.ts";

export class ApplicationsStore {
	applications: Application[] | undefined = undefined;
	selectedApplication: Application | undefined = undefined;
	newApplicationName: string = '';
	fetcher: Fetcher;

	constructor(rootStore: RootStore) {
		this.fetcher = new Fetcher(rootStore);
		makeAutoObservable(this);
	}

	selectApplication(application: Application | undefined) {
		this.selectedApplication = application;
	}

	setNewApplicationName(name: string) {
		this.newApplicationName = name;
	}

	async getAllApplications() {
		const applications = await this.fetcher.executeAsync(() => {
			return applicationsRequests.getAllApplications();
		});

		runInAction(() => {
			if (applications) {
				this.applications = applications;
			}
		});
	}

	async saveApplication() {
		if (!this.newApplicationName) return;

		const name = this.newApplicationName;

		await this.fetcher.executeAsync(() => {
			return applicationsRequests.saveApplication(name);
		});

		await this.getAllApplications();

		runInAction(() => {
			this.newApplicationName = '';
			this.selectedApplication = undefined;
		});
	}

	async updateApplication() {
		if (!this.selectedApplication) return;

		const applicationId = this.selectedApplication.id;

		await this.fetcher.executeAsync(() => {
			return applicationsRequests.updateApplication({
				id: applicationId,
				name: this.newApplicationName
			});
		});

		await this.getAllApplications();

		runInAction(() => {
			this.newApplicationName = '';
			this.selectedApplication = undefined;
		});
	}

	async deleteApplication() {
		if (!this.selectedApplication) return;

		const applicationId = this.selectedApplication.id;

		await this.fetcher.executeAsync(() => {
			return applicationsRequests.deleteApplication(applicationId);
		});

		await this.getAllApplications();

		runInAction(() => {
			this.selectedApplication = undefined;
		});
	}
}