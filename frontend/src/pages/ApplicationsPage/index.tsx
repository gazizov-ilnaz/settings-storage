import React, {type FC} from 'react';
import ApplicationsTable from "../../components/ApplicationsTable";
import {Box, Grid,} from "@chakra-ui/react";
import SettingsTable from "@/components/SettingsTable";
import {observer} from "mobx-react-lite";
import {useStore} from "@/stores/rootStore.ts";

const ApplicationsPage: FC = observer(() => {
	const {applicationsStore} = useStore();

	return (
		<>
			<Grid templateColumns="repeat(2, 1fr)" gap="6">
				<Box flex="1">
					<ApplicationsTable/>
				</Box>
				<Box flex="1">
					{applicationsStore.selectedApplication && (
						<SettingsTable/>
					)}
				</Box>
			</Grid>
		</>
	);
})

export default ApplicationsPage;