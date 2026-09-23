import {makeAutoObservable} from "mobx";
import * as accountsRequests from "@/requests/AccountsRequests.ts";
import {RootStore} from "@/stores/rootStore.ts";
import {deleteToken} from "@/requests/MainRequest.ts";
import {Fetcher} from "@/stores/fetcher.ts";

export class AccountStore {
	rootStore: RootStore;
	fetcher: Fetcher;

	constructor(rootStore: RootStore) {
		this.rootStore = rootStore;
		this.fetcher = new Fetcher(rootStore);

		makeAutoObservable(this, {
			rootStore: false
		});
	}

	async loginUser(login: string, password: string) {
		await this.fetcher.executeAsync(() => {
			return accountsRequests.login(login, password);
		});

		await this.rootStore.userStore.getCurrentUser();
	}

	async registerUser(email: string, login: string, password: string) {
		await this.fetcher.executeAsync(() => {
			return accountsRequests.register(email, login, password);
		});

		await this.rootStore.userStore.getCurrentUser();
	}

	async logoutUser() {
		deleteToken();
		this.rootStore.userStore.currentUser = undefined;
		this.rootStore.applicationsStore.applications = undefined;
		this.rootStore.applicationsStore.selectedApplication = undefined;
		this.rootStore.settingsStore.settings = undefined;
		this.rootStore.administrationStore.users = undefined;
		this.rootStore.errorStore.clearAll();
	}
}