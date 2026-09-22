import {UserStore} from "@/stores/userStore.ts";
import {createContext, useContext} from "react";
import {ErrorStore} from "@/stores/errorStore.ts";
import {AdministrationStore} from "@/stores/administrationStore.ts";
import {ApplicationsStore} from "@/stores/applicationsStore.ts";
import {SettingsStore} from "@/stores/settingsStore.ts";
import {AccountStore} from "@/stores/accountStore.ts";

export class RootStore {
	userStore!: UserStore;
	accountStore!: AccountStore;
	administrationStore!: AdministrationStore;
	applicationsStore!: ApplicationsStore;
	settingsStore!: SettingsStore;
	errorStore!: ErrorStore;

	constructor() {
		this.init();
	}

	init() {
		this.userStore = new UserStore(this);
		this.accountStore = new AccountStore(this);
		this.administrationStore = new AdministrationStore(this);
		this.applicationsStore = new ApplicationsStore(this);
		this.settingsStore = new SettingsStore(this);
		this.errorStore = new ErrorStore();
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