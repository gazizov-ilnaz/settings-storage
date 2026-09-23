import {makeAutoObservable, runInAction} from "mobx";
import type {User} from "@/types/User.ts";
import * as usersRequests from "@/requests/UsersRequests.ts";
import {RootStore} from "@/stores/rootStore.ts";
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
			return usersRequests.getCurrentUser();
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
}