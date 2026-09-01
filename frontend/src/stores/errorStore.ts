import {makeAutoObservable} from 'mobx';

export type AlertStatusType = "error" | "warning" | "info" | "success";

export interface IError {
	id: string;
	message: string;
	status: AlertStatusType;
	code?: string;
}

export class ErrorStore  {
	errors: IError[] | undefined = undefined;

	constructor() {
		makeAutoObservable(this);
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