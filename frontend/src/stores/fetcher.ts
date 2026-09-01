import {makeAutoObservable, runInAction} from "mobx";
import type {RootStore} from "@/stores/rootStore.ts";

export class Fetcher {
	rootStore: RootStore;
	isLoading: boolean = false;

	constructor(rootStore: RootStore) {
		this.rootStore = rootStore;
		makeAutoObservable(this, {
			rootStore: false
		});
	}

	async executeAsync<T>(fn: () => Promise<T>): Promise<T | void | null> {
		try {
			runInAction(() => {
				this.isLoading = true;
			});

			const result = await fn();

			return result;
		} catch (error: any) {
			runInAction(() => {
				this.isLoading = false;
				this.rootStore.errorStore.setError(error.message, error.code);
			});

			return null;
		} finally {
			runInAction(() => {
				this.isLoading = false;
			});
		}
	}
}