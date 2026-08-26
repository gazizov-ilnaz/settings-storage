import {RequestMethod} from "../types/enums/RequestMethod";
import type {Token} from "@/types/Token.ts";

const setToken = (token: Token) => {
	document.cookie = `Bearer=${token.token}; max-age=86400; path=/; secure`;
}

const getToken = () => {
	const matches = document.cookie.match(new RegExp(
		"(?:^|; )" + 'Bearer'.replace(/([\.$?*|{}\(\)\[\]\\\/\+^])/g, '\\$1') + "=([^;]*)"
	));
	return matches ? decodeURIComponent(matches[1]) : undefined;
}

const deleteToken = () => {
	document.cookie = `Bearer=''; max-age=0; path=/; secure`;
}

const request = async (url: string, method: RequestMethod, data?: any) => {
	const response = await fetch(url, {
		method: method,
		mode: "same-origin",
		cache: "no-cache",
		credentials: "same-origin",
		referrerPolicy: "no-referrer",
		headers: {
			"Content-Type": "application/json",
			"Authorization": `Bearer ${getToken()}`,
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
