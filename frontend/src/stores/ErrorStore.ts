import {makeAutoObservable} from 'mobx';
import {RootStore} from "@/stores/rootStore.ts";

export type AlertStatusType = "error" | "warning" | "info" | "success";

export interface IError {
	id: string;
	message: string;
	status: AlertStatusType;
	code?: string;
}

export class ErrorStore  {
	rootStore: RootStore;
	errors: IError[] | undefined = undefined;

	constructor(rootStore: RootStore) {
		this.rootStore = rootStore;
		makeAutoObservable(this, {
			rootStore: false
		});
	}

	setError(message: string, code?: string, status: AlertStatusType = "error") {
		const newError: IError  = {
			id: Math.random().toString(36).substring(2, 9),
			message,
			code,
			status,
		};

		if (this.errors) {
			this.errors.push(newError);
		} else {
			this.errors = [newError];
		}

	}

	clearError(id: string) {
		if (this.errors) {
			this.errors = this.errors.filter((error) => error.id !== id);
		}
	}

	clearAll() {
		this.errors = undefined;
	}
}