import {makeAutoObservable, runInAction} from "mobx";
import type {User} from "@/types/User.ts";
import * as accountsRequests from "@/requests/AccountsRequests.ts";
import * as usersRequests from "@/requests/UsersRequests.ts";
import {RootStore} from "@/stores/rootStore.ts";
import {deleteToken} from "@/requests/MainRequest.ts";

export class UserStore {
	rootStore: RootStore;
	currentUser: User | undefined = undefined;

	constructor(rootStore: RootStore) {
		this.rootStore = rootStore;
		makeAutoObservable(this, {
			rootStore: false
		});
	}

	async getCurrentUser() {
		await this.rootStore.executeAsync(async () => {
			const user: User = await accountsRequests.getCurrentUser();

			runInAction(() => {
				this.currentUser = user;
			});
		});
	}

	async updateCurrentUser(data: User) {
		await this.rootStore.executeAsync(async () => {
			await usersRequests.updateUser(data);
			const user: User = await accountsRequests.getCurrentUser();

			runInAction(() => {
				this.currentUser = user;
			});
		});
	}

	async registerUser(email: string, login: string, password: string) {
		await this.rootStore.executeAsync(async () => {
			await accountsRequests.registerUser(email, login, password);
			const user: User = await accountsRequests.getCurrentUser();

			runInAction(() => {
				this.currentUser = user;
			});
		});
	}

	async loginUser(login: string, password: string) {
		await this.rootStore.executeAsync(async () => {
			await accountsRequests.loginUser(login, password);
			const user: User = await accountsRequests.getCurrentUser();

			runInAction(() => {
				this.currentUser = user;
			});
		});
	}

	logoutUser() {
		deleteToken();
		this.currentUser = undefined;
		this.rootStore.applicationsStore.applications = undefined;
		this.rootStore.settingsStore.settings = undefined;
		this.rootStore.administrationStore.users = undefined;
		this.rootStore.errorStore.clearAll();
		// this.rootStore.init();
	}
}