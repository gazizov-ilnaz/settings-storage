import {makeAutoObservable, runInAction} from "mobx";
import * as applicationsRequests from "@/requests/ApplicationsRequests.ts";
import {RootStore} from "@/stores/rootStore.ts";
import type {Application} from "@/types/Applicaton.ts";

export class ApplicationsStore {
	rootStore: RootStore;
	applications: Application[] | undefined = undefined;

	selectedApplication: Application | undefined = undefined;
	newApplicationName: string = '';

	constructor(rootStore: RootStore) {
		this.rootStore = rootStore;
		makeAutoObservable(this, {
			rootStore: false
		});
	}

	selectApplication(application: Application | undefined) {
		this.selectedApplication = application;
	}

	setNewApplicationName(name: string) {
		this.newApplicationName = name;
	}

	async getAllApplications() {
		await this.rootStore.executeAsync(async () => {
			const applications = await applicationsRequests.getAllApplications();

			runInAction(() => {
				this.applications = applications;
			});
		});
	}

	async saveApplication() {
		await this.rootStore.executeAsync(async () => {
			if (this.newApplicationName) {
				await applicationsRequests.saveApplication(this.newApplicationName);
				await this.getAllApplications();

				runInAction(() => {
					this.newApplicationName = '';
				});
			}
		});
	}

	async updateApplication() {
		await this.rootStore.executeAsync(async () => {
			if (this.selectedApplication) {
				await applicationsRequests.updateApplication({
					id: this.selectedApplication.id,
					name: this.newApplicationName
				});
				await this.getAllApplications();

				runInAction(() => {
					this.newApplicationName = '';
				});
			}
		});
	}

	async deleteApplication() {
		await this.rootStore.executeAsync(async () => {
			if (this.selectedApplication) {
				await applicationsRequests.deleteApplication(this.selectedApplication.id);
				await this.getAllApplications();

				runInAction(() => {
					this.selectedApplication = undefined;
				});
			}
		});
	}
}