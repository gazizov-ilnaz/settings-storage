import {makeAutoObservable, runInAction} from "mobx";
import type {User} from "@/types/User.ts";
import * as accountsRequests from "@/requests/AccountsRequests.ts";
import * as usersRequests from "@/requests/UsersRequests.ts";
import {RootStore} from "@/stores/rootStore.ts";
import {deleteToken} from "@/requests/MainRequest.ts";
import {Fetcher} from "@/stores/fetcher.ts";

export class UserStore {
	rootStore: RootStore;
	currentUser: User | undefined = undefined;
	fetcher: Fetcher;

	constructor(rootStore: RootStore) {
		this.rootStore = rootStore;
		this.fetcher = new Fetcher(rootStore);

		makeAutoObservable(this, {
			rootStore: false
		});
	}

	async getCurrentUser() {
		const user = await this.fetcher.executeAsync(() => {
			return accountsRequests.getCurrentUser();
		});

		runInAction(() => {
			if (user) {
				this.currentUser = user;
			}
		});
	}

	async updateCurrentUser(data: User) {
		await this.fetcher.executeAsync(() => {
			return usersRequests.updateUser(data);
		});

		await this.getCurrentUser();
	}

	async registerUser(email: string, login: string, password: string) {
		await this.fetcher.executeAsync(() => {
			return accountsRequests.registerUser(email, login, password);
		});

		await this.getCurrentUser();
	}

	async loginUser(login: string, password: string) {
		await this.fetcher.executeAsync(() => {
			return accountsRequests.loginUser(login, password);
		});

		await this.getCurrentUser();
	}

	async logoutUser() {
		deleteToken();
		this.currentUser = undefined;
		this.rootStore.applicationsStore.applications = undefined;
		this.rootStore.applicationsStore.selectedApplication = undefined;
		this.rootStore.settingsStore.settings = undefined;
		this.rootStore.administrationStore.users = undefined;
		this.rootStore.errorStore.clearAll();
		// this.rootStore.init();
	}
}