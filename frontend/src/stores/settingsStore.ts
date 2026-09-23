import {makeAutoObservable, runInAction} from "mobx";
import * as settingsRequests from "@/requests/SettingsRequests.ts";
import {RootStore} from "@/stores/rootStore.ts";
import type {Setting} from "@/types/Setting.ts";
import {Fetcher} from "@/stores/fetcher.ts";

export class SettingsStore {
	rootStore: RootStore;
	settings: Setting[] | undefined = undefined;
	selectedSetting: Setting | undefined = undefined;
	fetcher: Fetcher;

	constructor(rootStore: RootStore) {
		this.rootStore = rootStore;
		this.fetcher = new Fetcher(rootStore);

		makeAutoObservable(this, {
			rootStore: false
		});
	}

	selectSetting(setting: Setting) {
		this.selectedSetting = setting;
	}

	get selectedApplication() {
		return this.rootStore.applicationsStore.selectedApplication;
	}

	async getAllSettings() {
		if (!this.selectedApplication) return;

		const applicationId = this.selectedApplication.id;

		const settings = await this.fetcher.executeAsync(() => {
			return settingsRequests.getAllSettings(applicationId);
		});

		runInAction(() => {
			if (settings && settings.length > 0) {
				this.settings = settings;
			} else {
				this.settings = undefined;
			}
		});
	}

	async createSetting() {
		if (!this.selectedApplication || !this.selectedSetting) return;

		const applicationId = this.selectedApplication.id;
		const setting = this.selectedSetting;

		await this.fetcher.executeAsync(() => {
			return settingsRequests.createSetting(
				applicationId,
				setting.name,
				setting.value,
			);
		});

		await this.getAllSettings();

		runInAction(() => {
			this.selectedSetting = undefined;
		});
	}

	async updateSetting() {
		if (!this.selectedApplication || !this.selectedSetting) return;

		const setting = this.selectedSetting;

		await this.fetcher.executeAsync(() => {
			return settingsRequests.updateSetting(setting);
		});

		await this.getAllSettings();

		runInAction(() => {
			this.selectedSetting = undefined;
		});
	}

	async deleteSetting() {
		if (!this.selectedApplication || !this.selectedSetting) return;

		const settingId = this.selectedSetting.id;

		await this.fetcher.executeAsync(() => {
			return settingsRequests.deleteSetting(settingId);
		});

		await this.getAllSettings();

		runInAction(() => {
			this.selectedSetting = undefined;
		});
	}
}