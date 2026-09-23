import type {UserRole} from "@/types/enums/UserRole.ts";

export interface User {
	id: number;
	login: string;
	email: string;
	role: UserRole;
	firstName: string;
	lastName: string;
}