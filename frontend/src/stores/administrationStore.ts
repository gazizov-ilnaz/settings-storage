import {makeAutoObservable, runInAction} from "mobx";
import type {User} from "@/types/User.ts";
import * as accountsRequests from "@/requests/AccountsRequests.ts";
import * as usersRequests from "@/requests/UsersRequests.ts";
import {RootStore} from "@/stores/rootStore.ts";

export class AdministrationStore {
	rootStore: RootStore;
	users: User[] | undefined = undefined;

	selectedUser: User | undefined = undefined;

	constructor(rootStore: RootStore) {
		this.rootStore = rootStore;
		makeAutoObservable(this, {
			rootStore: false
		});
	}

	selectUser(user: User) {
		this.selectedUser = user;
	}

	async getAllUsers() {
		await this.rootStore.executeAsync(async () => {
			const users: User[] = await usersRequests.getAllUsers();

			runInAction(() => {
				this.users = users;
			});
		});
	}

	async deleteUser() {
		await this.rootStore.executeAsync(async () => {
			if (this.selectedUser) {
				await accountsRequests.deleteUser(this.selectedUser.id);
				await this.getAllUsers()
			}

			runInAction(() => {
				this.selectedUser = undefined;
			});
		});
	}
}