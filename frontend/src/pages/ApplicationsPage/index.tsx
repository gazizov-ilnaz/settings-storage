import React, {type ChangeEventHandler, type FC, useCallback, useEffect} from 'react';
import ApplicationsTable from "../../components/ApplicationsTable";
import {Box, Button, Code, Grid, Input, useDialog} from "@chakra-ui/react";
import {LuPlus, LuRefreshCcw} from "react-icons/lu";
import SettingsTable from "@/components/SettingsTable";
import CustomDialog from "@/components/CustomDialog";
import {observer} from "mobx-react-lite";
import {useStore} from "@/stores/rootStore.ts";

const ApplicationsPage: FC = observer(() => {
	const {userStore, applicationsStore} = useStore();

	const dialogCreate = useDialog();

	const changeApplicationName: ChangeEventHandler<HTMLInputElement> = (e) => {
		applicationsStore.setNewApplicationName(e.target.value);
	}

	const getAllApplications = useCallback(async () => {
		await applicationsStore.getAllApplications();
	}, [applicationsStore]);

	const createApplication = useCallback(async () => {
		await applicationsStore.saveApplication();
	}, [applicationsStore]);

	useEffect(() => {
		if (userStore.currentUser) {
			getAllApplications();
		}
		
	}, [getAllApplications, userStore.currentUser])

	return (
		<>
			<CustomDialog
				title="Create application"
				useDialogReturn={dialogCreate}
				saveButtonParms={{
					onClick: createApplication,
					text: "Create",
				}}
			>
				<Input
					name="ApplicationName"
					placeholder="Application name"
					onChange={changeApplicationName}
				/>
			</CustomDialog>
			<Grid templateColumns="repeat(2, 1fr)" gap="6">
				<Box maxWidth="400px">
					<Button
						variant="ghost"
						onClick={getAllApplications}
					>
						<LuRefreshCcw size={24}/>
					</Button>
					<Button
						variant="ghost"
						onClick={() => dialogCreate.setOpen(true)}
					>
						<LuPlus size={24}/>
					</Button>
					<ApplicationsTable/>
					<Code alignSelf="flex-start">
						{JSON.stringify(applicationsStore.selectedApplication, null, 2)}
					</Code>
				</Box>
				<Box flex="1" minWidth="400px">
					{applicationsStore.selectedApplication && (
						<SettingsTable/>
					)}
				</Box>
			</Grid>
		</>
	);
})

export default ApplicationsPage;