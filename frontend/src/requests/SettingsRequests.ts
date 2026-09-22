import {RequestMethod} from "../types/enums/RequestMethod";
import {request} from "@/requests/MainRequest.ts";
import type {Setting} from "@/types/Setting.ts";

const SETTINGS_API = "api/settings";

const getAllSettings = async (applicationId: number): Promise<Setting[]> => {
	return await request<Setting[]>(`${SETTINGS_API}/all/${applicationId}`, RequestMethod.GET);
}

const getSetting = async (id: number): Promise<Setting> => {
	return await request<Setting>(`${SETTINGS_API}/${id}`, RequestMethod.GET);
}

const createSetting = async (applicationId: number, name: string, value: string): Promise<void> => {
	return await request<void>(`${SETTINGS_API}`, RequestMethod.POST, {
		applicationId,
		name,
		value
	});
}

const updateSetting = async (setting: Setting): Promise<void> => {
	return await request<void>(`${SETTINGS_API}`, RequestMethod.PUT, {
		id: setting.id,
		name: setting.name,
		value: setting.value
	});
}

const deleteSetting = async (id: number): Promise<void> => {
	return await request<void>(`${SETTINGS_API}/${id}`, RequestMethod.DELETE);
}

export {
	getAllSettings,
	getSetting,
	createSetting,
	updateSetting,
	deleteSetting,
};