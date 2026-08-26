import React, {type ChangeEventHandler, type FC, useCallback} from 'react';
import type {Application} from "@/types/Applicaton.ts";
import {createListCollection, Input, Listbox, useDialog} from "@chakra-ui/react";
import MenuButton from "@/components/MenuButton";
import CustomDialog from "@/components/CustomDialog";
import {observer} from "mobx-react-lite";
import {useStore} from "@/stores/rootStore.ts";

const ApplicationsTable: FC = observer(() => {
	const {applicationsStore} = useStore();

	const dialogEdit = useDialog();
	const dialogDelete = useDialog();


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
			value: application.id,
			application: application,
		}))
	}) : null;

	return (
		<>
			<CustomDialog
				title="Edit application"
				useDialogReturn={dialogEdit}
				saveButtonParms={{
					onClick: editApplication,
					text: "Edit",
				}}
			>
				<Input
					defaultValue={applicationsStore.selectedApplication?.name}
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
			{applicationsCollection && (
				<Listbox.Root
					minWidth="400px" maxWidth="400px"
					minHeight="400px" maxHeight="400px"
					variant="subtle"
					collection={applicationsCollection}
					onValueChange={(details) =>
						handleSetSelectedApplication(details.items[0].application)
					}
				>
					<Listbox.Content>
						{applicationsCollection.items.map((item) => (
							<Listbox.Item
								item={item}
								key={item.value}
								minHeight="60px"
							>
								<Listbox.ItemText>
									{item.label.length > 30 ? `${item.label.slice(0, 30)}...` : item.label}
								</Listbox.ItemText>
								<MenuButton
									item={item.application}
									isVisible={item.application.id === applicationsStore.selectedApplication?.id}
									editItem={() => {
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
			)}
		</>
	);
})

export default ApplicationsTable;