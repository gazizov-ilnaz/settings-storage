import type {FC} from "react";
import UsersTable from "@/components/UsersTable";
import {observer} from "mobx-react-lite";

const AdministrationPage: FC = observer(() => {

	return (
		<>
			<UsersTable/>
		</>
	);
})

export default AdministrationPage