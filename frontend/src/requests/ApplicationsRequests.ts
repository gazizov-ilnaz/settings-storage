import {RequestMethod} from "../types/enums/RequestMethod";
import type {Application} from "../types/Applicaton";
import {request} from "@/requests/MainRequest.ts";

const APPLICATIONS_API = "api/applications";

const getAllApplications = async (): Promise<Application[]> => {
	return await request<Application[]>(`${APPLICATIONS_API}`, RequestMethod.GET);
}

const getApplication = async (id: number): Promise<Application> => {
	return await request<Application>(`${APPLICATIONS_API}/${id}`, RequestMethod.GET);
}

const saveApplication = async (name: string): Promise<void> => {
	return await request<void>(`${APPLICATIONS_API}`, RequestMethod.POST, {name});
}

const updateApplication = async (application: Application): Promise<void> => {
	return await request<void>(`${APPLICATIONS_API}`, RequestMethod.PUT, application);
}

const deleteApplication = async (id: number): Promise<void> => {
	return await request<void>(`${APPLICATIONS_API}/${id}`, RequestMethod.DELETE);
}

export {
	getAllApplications,
	getApplication,
	saveApplication,
	updateApplication,
	deleteApplication,
};