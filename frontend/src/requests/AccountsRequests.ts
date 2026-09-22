import {request, setToken} from "@/requests/MainRequest.ts";
import {RequestMethod} from "@/types/enums/RequestMethod.ts";
import type {Token} from "@/types/Token.ts";
import type {Account} from "@/types/Account.ts";

const ACCOUNTS_API = "api/accounts";

const login = async (login: string, password: string): Promise<Token> => {
	const token: Token = await request<Token>(`${ACCOUNTS_API}/login`, RequestMethod.POST, {login, password});
	setToken(token);
	return token;
}

const register = async (email: string, login: string, password: string): Promise<Token> => {
	const token: Token = await request<Token>(`${ACCOUNTS_API}/register`, RequestMethod.POST, {email, login, password});
	setToken(token);
	return token;
}

const updateAccount = async (account: Account): Promise<Account> => {
	return await request<Account>(`${ACCOUNTS_API}`, RequestMethod.PUT, account);
}

const deleteAccount = async (): Promise<void> => {
	return await request(`${ACCOUNTS_API}`, RequestMethod.DELETE);
}

export {
	login,
	register,
	updateAccount,
	deleteAccount,
}