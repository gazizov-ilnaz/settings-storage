import type {UserRole} from "@/types/enums/UserRole.ts";

export interface Account {
	id: number;
	email: string;
	login: string;
	password: string;
	role: UserRole;
}