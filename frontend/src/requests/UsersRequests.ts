import {request} from "@/requests/MainRequest.ts";
import {RequestMethod} from "@/types/enums/RequestMethod.ts";
import type {User} from "@/types/User.ts";

const USERS_API = "api/users";

const getCurrentUser = async (): Promise<User | null> => {
	return await request<User | null>(`${USERS_API}/me`, RequestMethod.GET);
}

const getAllUsers = async (): Promise<User[]> => {
	return await request<User[]>(`${USERS_API}`, RequestMethod.GET);
}

const getUserById = async (id: number): Promise<User> => {
	return await request<User>(`${USERS_API}/${id}`, RequestMethod.GET);
}

const updateUser = async (user: User): Promise<User> => {
	return await request<User>(`${USERS_API}`, RequestMethod.PUT, user);
}

const deleteUser = async (id: number): Promise<void> => {
	return await request<void>(`${USERS_API}/${id}`, RequestMethod.DELETE);
}

export {
	getCurrentUser,
	getAllUsers,
	getUserById,
	updateUser,
	deleteUser,
}