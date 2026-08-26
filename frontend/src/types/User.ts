import type {Application} from "./Applicaton";
import type {Account} from "@/types/Account.ts";

export interface User {
	id: number;
	login: string;
	email: string;
	role: string;
	firstName: string;
	lastName: string;
	application: Application;
	account: Account
}