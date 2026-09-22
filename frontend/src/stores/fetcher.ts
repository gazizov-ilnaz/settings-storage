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

	async executeAsync<T>(fn: () => Promise<T>): Promise<T> {
		try {
			runInAction(() => {
				this.isLoading = true;
			});

			return await fn();
		} catch (error) {
			runInAction(() => {
				this.isLoading = false;
				const err = error as Error & { code?: string };
				this.rootStore.errorStore.setError(err.message, err.code);
			});

			throw error;
		} finally {
			runInAction(() => {
				this.isLoading = false;
			});
		}
	}
}