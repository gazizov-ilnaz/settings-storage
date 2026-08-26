import {makeAutoObservable, runInAction} from "mobx";
import * as settingsRequests from "@/requests/SettingsRequests.ts";
import {RootStore} from "@/stores/rootStore.ts";
import type {Setting} from "@/types/Setting.ts";

export class SettingsStore {
	rootStore: RootStore;
	settings: Setting[] | undefined = undefined;

	selectedSetting: Setting | undefined = undefined;

	constructor(rootStore: RootStore) {
		this.rootStore = rootStore;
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
		await this.rootStore.executeAsync(async () => {
			if (this.selectedApplication) {
				const settings = await settingsRequests.getAllSettings(this.selectedApplication.id);

				runInAction(() => {
					this.settings = settings;
				});
			}
		});
	}

	async createSetting() {
		await this.rootStore.executeAsync(async () => {
			if (this.selectedApplication && this.selectedSetting) {
				await settingsRequests.createSetting(
					this.selectedApplication.id,
					this.selectedSetting.name,
					this.selectedSetting.value,
				);
				await this.getAllSettings();

				runInAction(() => {
					this.selectedSetting = undefined;
				});
			}
		});
	}

	async updateSetting() {
		await this.rootStore.executeAsync(async () => {
			if (this.selectedApplication && this.selectedSetting) {
				await settingsRequests.updateSetting(this.selectedSetting);
				await this.getAllSettings();

				runInAction(() => {
					this.selectedSetting = undefined;
				});
			}
		});
	}

	async deleteSetting() {
		await this.rootStore.executeAsync(async () => {
			if (this.selectedApplication && this.selectedSetting) {
				await settingsRequests.deleteSetting(this.selectedSetting.id);
				await this.getAllSettings();

				runInAction(() => {
					this.selectedSetting = undefined;
				});
			}
		});
	}
}