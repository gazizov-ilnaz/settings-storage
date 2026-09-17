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

const request = async (url: string, method: RequestMethod, data?: any) => {
	const token = getToken();
	const fullUrl = `${API_BASE ? `${API_BASE}/` : ''}${url}`;

	const response = await fetch(fullUrl, {
		method: method,
		mode: "cors",
		// mode: "same-origin",
		cache: "no-cache",
		credentials: "omit",
		// credentials: "same-origin",
		referrerPolicy: "no-referrer",
		headers: {
			"Content-Type": "application/json",
			"Authorization": `Bearer ${token}`,
		},
		body: data ? JSON.stringify(data) : null,
	});

	const text = await response.text();
	const JsonObj = text ? JSON.parse(text) : null;

	if (!response.ok) {
		if (JsonObj) {
			throw new Error(`Status: ${JsonObj.status} ${JsonObj.message}`);
		}
		if (!JsonObj && !response.url.includes('/me')) {
			throw new Error(`Status: ${response.status} ${response.statusText} ${response.url}`);
		}
	}

	return JsonObj;
}

export {
	setToken,
	getToken,
	deleteToken,
	request,
};
