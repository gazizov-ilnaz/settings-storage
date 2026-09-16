import type {User} from "./User";
import type {Setting} from "./Setting";

export interface Application {
	id: number;
	name: string;
	user?: User;
	settings?: Setting[];
}