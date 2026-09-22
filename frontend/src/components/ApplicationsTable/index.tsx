import React, {type ChangeEventHandler, type FC, useCallback, useEffect} from 'react';
import type {Application} from "@/types/Applicaton.ts";
import {Button, createListCollection, Flex, Input, Listbox, Text, useDialog} from "@chakra-ui/react";
import MenuButton from "@/components/MenuButton";
import CustomDialog from "@/components/CustomDialog";
import {observer} from "mobx-react-lite";
import {useStore} from "@/stores/rootStore.ts";
import {LuPlus} from "react-icons/lu";
import {ButtonRefresh} from "@/components/ButtonRefresh";

const ApplicationsTable: FC = observer(() => {
	const {userStore, applicationsStore} = useStore();

	const dialogCreate = useDialog();
	const dialogEdit = useDialog();
	const dialogDelete = useDialog();

	const getAllApplications = useCallback(async () => {
		await applicationsStore.getAllApplications();
	}, [applicationsStore]);

	useEffect(() => {
		if (userStore.currentUser && !applicationsStore.fetcher.isLoading) {
			getAllApplications();
		}
	}, [userStore.currentUser]);

	const createApplication = useCallback(async () => {
		await applicationsStore.saveApplication();
	}, [applicationsStore]);

	const editApplication = useCallback(async () => {
		await applicationsStore.updateApplication();
	}, [applicationsStore]);

	const deleteApplication = useCallback(async () => {
		await applicationsStore.deleteApplication()
	}, [applicationsStore]);


	const handleSetSelectedApplication = (application: Application | undefined) => {
		applicationsStore.selectApplication(application);
	}

	const changeApplicationName: ChangeEventHandler<HTMLInputElement> = (e) => {
		applicationsStore.setNewApplicationName(e.target.value);
	}

	const applicationsCollection = applicationsStore.applications ? createListCollection({
		items: applicationsStore.applications.map(application => ({
			label: application.name,
			value: String(application.id),
			application: application,
		}))
	}) : null;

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
					value={applicationsStore.newApplicationName}
					placeholder="Application name"
					onChange={changeApplicationName}
				/>
			</CustomDialog>
			<CustomDialog
				title="Edit application"
				useDialogReturn={dialogEdit}
				saveButtonParms={{
					onClick: editApplication,
					text: "Edit",
				}}
			>
				<Input
					value={applicationsStore.newApplicationName}
					placeholder="Application name"
					onChange={changeApplicationName}
				/>
			</CustomDialog>
			<CustomDialog
				title="Delete application"
				useDialogReturn={dialogDelete}
				saveButtonParms={{
					onClick: deleteApplication,
					colorPalette: "red",
					text: "Delete",
				}}
			>
				{`Delete ${applicationsStore.selectedApplication?.name}?`}
			</CustomDialog>
			<Flex gap="1">
				<ButtonRefresh
					aria-label="Refresh applications"
					variant="ghost"
					onClick={getAllApplications}
					isLoading={applicationsStore.fetcher.isLoading}
				/>
				<Button
					aria-label="Add application"
					variant="ghost"
					onClick={() => {
						applicationsStore.setNewApplicationName('');
						dialogCreate.setOpen(true);
					}}
				>
					<LuPlus size={24}/>
				</Button>
			</Flex>
			{applicationsCollection && applicationsCollection.items.length > 0 ? (
				<Listbox.Root
					variant="subtle"
					collection={applicationsCollection}
					value={applicationsStore.selectedApplication ? [String(applicationsStore.selectedApplication.id)] : []}
					onValueChange={(details) =>
						handleSetSelectedApplication(details.items[0].application)
					}
				>
					<Listbox.Content
						minW="400px"
						minH="400px"
						maxH="400px"
					>
						{applicationsCollection.items.map((item) => (
							<Listbox.Item
								item={item}
								key={item.value}
								minH="60px"
								maxH="60px"
							>
								<Listbox.ItemText
									textOverflow="ellipsis"
									overflow="hidden"
									whiteSpace="nowrap"
								>
									{item.label}
								</Listbox.ItemText>
								<MenuButton
									item={item.application}
									isVisible={item.application.id === applicationsStore.selectedApplication?.id}
									editItem={() => {
										applicationsStore.setNewApplicationName(applicationsStore.selectedApplication?.name ?? '');
										dialogEdit.setOpen(true);
									}}
									deleteItem={() => {
										dialogDelete.setOpen(true);
									}}
								/>
							</Listbox.Item>
						))}
					</Listbox.Content>
				</Listbox.Root>
			) : (
				<Text color="fg.muted" textAlign="center" py="8">
					No applications yet. Click + to create one.
				</Text>
			)}
		</>
	);
})

export default ApplicationsTable;