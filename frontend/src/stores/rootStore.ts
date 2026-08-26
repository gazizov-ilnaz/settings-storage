import {UserStore} from "@/stores/userStore.ts";
import {createContext, useContext} from "react";
import {ErrorStore} from "@/stores/ErrorStore.ts";
import {runInAction} from "mobx";
import {AdministrationStore} from "@/stores/administrationStore.ts";
import {ApplicationsStore} from "@/stores/applicationsStore.ts";
import {SettingsStore} from "@/stores/settingsStore.ts";

export class RootStore {
	applicationsStore!: ApplicationsStore;
	settingsStore!: SettingsStore;
	userStore!: UserStore;
	administrationStore!: AdministrationStore;
	errorStore!: ErrorStore;

	constructor() {
		this.init();
	}

	init() {
		this.applicationsStore = new ApplicationsStore(this);
		this.settingsStore = new SettingsStore(this);
		this.userStore = new UserStore(this);
		this.administrationStore = new AdministrationStore(this);
		this.errorStore = new ErrorStore(this);
	}

	async executeAsync<T>(fn: () => Promise<T>): Promise<T | null> {
		try {
			return await fn();
		} catch (error: any) {
			runInAction(() => {
				this.errorStore.setError(error.message, error.code);
			});
			return null;
		} finally {
			runInAction(() => {

			});
		}
	}
}

export const StoreContext = createContext<RootStore | null>(null);

export function useStore() {
	const context  = useContext(StoreContext);

	if (!context ) {
		throw new Error("You have forgotten to wrap your root component with RootStoreProvider");
	}

	return context ;
}