import {RequestMethod} from "../types/enums/RequestMethod";
import type {Token} from "@/types/Token.ts";

const BEARER_PREFIX = 'Bearer';
const API_BASE = import.meta.env.VITE_API_URL ?? '';

const setToken = (token: Token) => {
	localStorage.setItem(BEARER_PREFIX, token.token);
	// await cookieStore.set({
	// 	name: `${BEARER_PREFIX}`,
	// 	value: `${token.token}`,
	// 	expires: Date.now() + 60 * 60 * 24 * 31 * 1000,
	// 	path: '/',
	// 	sameSite: 'strict',
	// 	domain: null,
	// 	partitioned: false,
	// });
}

const getToken = () => {
	return localStorage.getItem(BEARER_PREFIX);
	// const cookieItem = await cookieStore.get(BEARER_PREFIX);
	// return cookieItem?.value;
}

const deleteToken = () => {
	localStorage.removeItem(BEARER_PREFIX);
	// await cookieStore.delete(BEARER_PREFIX);
}

const request = async <T = unknown>(url: string, method: RequestMethod, data?: unknown): Promise<T> => {
	const token = getToken();
	const fullUrl = `${API_BASE ? `${API_BASE}/` : ''}${url}`;

	const headers: Record<string, string> = {
		"Authorization": `Bearer ${token}`,
	};

	const hasBody = data !== undefined && data !== null;
	if (hasBody) {
		headers["Content-Type"] = "application/json";
	}

	const response = await fetch(fullUrl, {
		method: method,
		mode: "cors",
		cache: "no-cache",
		credentials: "omit",
		referrerPolicy: "no-referrer",
		headers,
		body: hasBody ? JSON.stringify(data) : null,
	});

	const text = await response.text();
	const JsonObj = text ? JSON.parse(text) : null;

	if (!response.ok) {
		if (response.status === 401) {
			deleteToken();
		}

		if (fullUrl.endsWith('/me')) {
			return null as unknown as T;
		}

		if (JsonObj) {
			const error = new Error(`Status: ${JsonObj.status} ${JsonObj.message}`) as Error & { code?: string };
			error.code = String(JsonObj.status);
			throw error;
		}

		const error = new Error(`Status: ${response.status} ${response.statusText} ${response.url}`) as Error & { code?: string };
		error.code = String(response.status);
		throw error;
	}

	return JsonObj;
}

export {
	setToken,
	getToken,
	deleteToken,
	request,
};