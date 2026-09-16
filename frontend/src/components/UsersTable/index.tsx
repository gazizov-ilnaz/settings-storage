import React, {type FC, useCallback, useEffect} from "react";
import MenuButton from "@/components/MenuButton";
import {Table, Text, useDialog} from "@chakra-ui/react";
import type {User} from "@/types/User.ts";
import CustomDialog from "@/components/CustomDialog";
import {observer} from "mobx-react-lite";
import {useStore} from "@/stores/rootStore.ts";
import {ButtonRefresh} from "@/components/ButtonRefresh";

const UsersTable: FC = observer(() => {
	const {userStore, administrationStore} = useStore();

	const dialogDelete = useDialog();

	const getAllUsers = useCallback(async () => {
		await administrationStore.getAllUsers();
	}, [administrationStore]);

	useEffect(() => {
		if (userStore.currentUser && !administrationStore.fetcher.isLoading) {
			getAllUsers();
		}

	}, [userStore.currentUser]);

	const onItemMenuClick = (user: User) => {
		administrationStore.selectUser(user);
		dialogDelete.setOpen(true);
	}

	const handleDelete = useCallback(async () => {
		await administrationStore.deleteUser();
	}, [administrationStore]);

	return (
		<>
			<CustomDialog
				title="Delete user"
				useDialogReturn={dialogDelete}
				saveButtonParms={{
					onClick: handleDelete,
					colorPalette: "red",
					text: "Delete",
				}}
			>
				{`Delete ${administrationStore.selectedUser?.firstName} ${administrationStore.selectedUser?.lastName}?`}
			</CustomDialog>
		<ButtonRefresh
			aria-label="Refresh users"
			variant="ghost"
			onClick={getAllUsers}
			isLoading={administrationStore.fetcher.isLoading}
		/>
		{administrationStore.users && administrationStore.users.length > 0 ? (
			<Table.ScrollArea borderWidth="1px" rounded="md" height="400px">
				<Table.Root size="sm" interactive>
					<Table.Header>
						<Table.Row>
							<Table.ColumnHeader>Name</Table.ColumnHeader>
							<Table.ColumnHeader>Login</Table.ColumnHeader>
							<Table.ColumnHeader>Email</Table.ColumnHeader>
							<Table.ColumnHeader>Role</Table.ColumnHeader>
							<Table.ColumnHeader textAlign="end" width={70}/>
						</Table.Row>
					</Table.Header>
					<Table.Body>
						{administrationStore.users.map((item) => (
							<Table.Row key={item.id}>
								<Table.Cell>{item.firstName} {item.lastName}</Table.Cell>
								<Table.Cell>{item.login}</Table.Cell>
								<Table.Cell>{item.email}</Table.Cell>
								<Table.Cell>{item.role}</Table.Cell>
								<Table.Cell textAlign="end" width={70}>
									<MenuButton
										item={item}
										isVisible={true}
										deleteItem={onItemMenuClick}
									/>
								</Table.Cell>
							</Table.Row>
						))}
					</Table.Body>
				</Table.Root>
			</Table.ScrollArea>
		) : (
			<Text color="fg.muted" textAlign="center" py="8">
				No users found.
			</Text>
		)}
		</>
	);
})

export default UsersTable;