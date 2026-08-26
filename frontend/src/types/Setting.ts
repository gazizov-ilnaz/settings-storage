import type {Application} from "./Applicaton";
import type {User} from "./User";

export interface Setting {
	id: number;
	name: string;
	value: string;
	user: User;
	application: Application;
}