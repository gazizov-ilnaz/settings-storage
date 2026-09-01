import {makeAutoObservable, runInAction} from "mobx";
import type {User} from "@/types/User.ts";
import * as accountsRequests from "@/requests/AccountsRequests.ts";
import * as usersRequests from "@/requests/UsersRequests.ts";
import {RootStore} from "@/stores/rootStore.ts";
import {Fetcher} from "@/stores/fetcher.ts";

export class AdministrationStore {
	users: User[] | undefined = undefined;
	selectedUser: User | undefined = undefined;
	fetcher: Fetcher;

	constructor(rootStore: RootStore) {
		this.fetcher = new Fetcher(rootStore);
		makeAutoObservable(this);
	}

	selectUser(user: User) {
		this.selectedUser = user;
	}

	async getAllUsers() {
		const users = await this.fetcher.executeAsync(() => {
			return usersRequests.getAllUsers();
		});

		runInAction(() => {
			if (users) {
				this.users = users;
			}
		});
	}

	async deleteUser() {
		if (!this.selectedUser) return;

		const userId = this.selectedUser.id;

		await this.fetcher.executeAsync(() => {
			return accountsRequests.deleteUser(userId);
		});

		runInAction(() => {
			this.selectedUser = undefined;
		});

		await this.getAllUsers()
	}
}