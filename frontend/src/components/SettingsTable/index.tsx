import React, {type ChangeEventHandler, type FC, useCallback, useEffect} from "react";
import MenuButton from "@/components/MenuButton";
import {LuPlus} from "react-icons/lu";
import {Box, Button, Flex, Input, Table, Text, useDialog} from "@chakra-ui/react";
import CustomDialog from "@/components/CustomDialog";
import {observer} from "mobx-react-lite";
import {useStore} from "@/stores/rootStore.ts";
import {ButtonRefresh} from "@/components/ButtonRefresh";

const SettingsTable: FC = observer(() => {
	const {applicationsStore, settingsStore} = useStore();

	const dialogCreate = useDialog();
	const dialogEdit = useDialog();
	const dialogDelete = useDialog();

	const getAllSettings = useCallback(async () => {
		await settingsStore.getAllSettings()
	}, [settingsStore]);

	useEffect(() => {
		if (applicationsStore.selectedApplication && !settingsStore.fetcher.isLoading) {
			getAllSettings();
		}
	}, [applicationsStore.selectedApplication]);

	const openCreateSettingDialog = useCallback(async () => {
		dialogCreate.setOpen(true);
		settingsStore.selectSetting({id: 0, name: '', value: ''});
	}, [settingsStore, dialogCreate]);

	const createSetting = useCallback(async () => {
		await settingsStore.createSetting()
	}, [settingsStore]);

	const editSetting = useCallback(async () => {
		await settingsStore.updateSetting()
	}, [settingsStore]);

	const deleteSetting = useCallback(async () => {
		await settingsStore.deleteSetting()
	}, [settingsStore]);


	const changeSettingName: ChangeEventHandler<HTMLInputElement> = (e) => {
		if (settingsStore.selectedSetting) {
			settingsStore.selectSetting({
				...settingsStore.selectedSetting,
				name: e.target.value
			});
		}
	}

	const changeSettingValue: ChangeEventHandler<HTMLInputElement> = (e) => {
		if (settingsStore.selectedSetting) {
			settingsStore.selectSetting({
				...settingsStore.selectedSetting,
				value: e.target.value
			});
		}
	}

	return (
		<>
			<CustomDialog
				title="Create setting"
				useDialogReturn={dialogCreate}
				saveButtonParms={{
					onClick: createSetting,
					text: "Create",
				}}
			>
				<Box padding="5px 0">
					<Input
						name="SettingName"
						value={settingsStore.selectedSetting?.name ?? ''}
						placeholder="Setting name"
						onChange={changeSettingName}
					/>
				</Box>
				<Box>
					<Input
						name="SettingValue"
						value={settingsStore.selectedSetting?.value ?? ''}
						placeholder="Setting value"
						onChange={changeSettingValue}
					/>
				</Box>
			</CustomDialog>
			<CustomDialog
				title="Edit setting"
				useDialogReturn={dialogEdit}
				saveButtonParms={{
					onClick: editSetting,
					text: "Edit",
				}}
			>
				<Box padding="5px 0">
					<Input
						name="SettingName"
						value={settingsStore.selectedSetting?.name ?? ''}
						placeholder="Setting name"
						onChange={changeSettingName}
					/>
				</Box>
				<Box>
					<Input
						name="SettingValue"
						value={settingsStore.selectedSetting?.value ?? ''}
						placeholder="Setting value"
						onChange={changeSettingValue}
					/>
				</Box>
			</CustomDialog>
			<CustomDialog
				title="Delete setting"
				useDialogReturn={dialogDelete}
				saveButtonParms={{
					onClick: deleteSetting,
					colorPalette: "red",
					text: "Delete",
				}}
			>
				{`Delete ${settingsStore.selectedSetting?.name}?`}
			</CustomDialog>
			<Flex gap="1">
				<ButtonRefresh
					aria-label="Refresh settings"
					variant="ghost"
					onClick={getAllSettings}
					isLoading={settingsStore.fetcher.isLoading}
				/>
				<Button
					aria-label="Add setting"
					variant="ghost"
					onClick={openCreateSettingDialog}
				>
					<LuPlus size={24}/>
				</Button>
			</Flex>
			{settingsStore.settings && settingsStore.settings.length > 0 && (
				<Table.ScrollArea
					borderWidth="1px"
					rounded="md"
					height="400px"
					minW="400px"
					padding="4px"
				>
					<Table.Root interactive>
						<Table.Body>
							{settingsStore.settings.map((item) => (
								<Table.Row
									key={item.id}
									height="60px"
								>
									<Table.Cell>{item.name}</Table.Cell>
									<Table.Cell>{item.value}</Table.Cell>
									<Table.Cell textAlign="end" width={70}>
										<MenuButton
											item={item}
											isVisible={true}
											editItem={(item) => {
												settingsStore.selectSetting(item);
												dialogEdit.setOpen(true);
											}}
											deleteItem={(item) => {
												settingsStore.selectSetting(item);
												dialogDelete.setOpen(true);
											}}
										/>
									</Table.Cell>
								</Table.Row>
							))}
						</Table.Body>
					</Table.Root>
				</Table.ScrollArea>
			)}
			{!settingsStore.settings && !settingsStore.fetcher.isLoading && (
				<Text color="fg.muted" textAlign="center" py="8">
					No settings yet. Click + to add one.
				</Text>
			)}
		</>
	);
})

export default SettingsTable;