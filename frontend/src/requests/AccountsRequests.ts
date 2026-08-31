import {request, setToken} from "@/requests/MainRequest.ts";
import {RequestMethod} from "@/types/enums/RequestMethod.ts";
import type {User} from "@/types/User.ts";
import type {Token} from "@/types/Token.ts";

const ACCOUNTS_API = "api/accounts";

const getCurrentUser = async (): Promise<User | null> => {
	return await request(`${ACCOUNTS_API}/me`, RequestMethod.GET);
}

const registerUser = async (email: string, login: string, password: string): Promise<Token> => {
	const token: Token = await request(`${ACCOUNTS_API}/register`, RequestMethod.POST, {email, login, password});
	await setToken(token);
	return token;
}

const loginUser = async (login: string, password: string): Promise<Token> => {
	const token: Token = await request(`${ACCOUNTS_API}/login`, RequestMethod.POST, {login, password});
	await setToken(token);
	return token;
}

const deleteUser = async (id: number): Promise<void> => {
	return await request(`${ACCOUNTS_API}/${id}`, RequestMethod.DELETE);
}

export {
	getCurrentUser,
	registerUser,
	loginUser,
	deleteUser,
}