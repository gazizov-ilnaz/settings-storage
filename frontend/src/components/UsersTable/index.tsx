import React, {type FC, useCallback} from "react";
import MenuButton from "@/components/MenuButton";
import {Button, Table, useDialog} from "@chakra-ui/react";
import {LuRefreshCcw} from "react-icons/lu";
import type {User} from "@/types/User.ts";
import CustomDialog from "@/components/CustomDialog";
import {observer} from "mobx-react-lite";
import {useStore} from "@/stores/rootStore.ts";

const UsersTable: FC = observer(() => {
	const {administrationStore} = useStore();

	const dialogDelete = useDialog();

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
				{`Delete ${administrationStore.selectedUser?.firstName}?`}
			</CustomDialog>
			<Button
				variant="ghost"
				onClick={() => administrationStore.getAllUsers()}
			>
				<LuRefreshCcw size={24}/>
			</Button>
			<Table.ScrollArea borderWidth="1px" rounded="md" height="400px">
				<Table.Root size="sm" interactive>
					<Table.Body>
						{administrationStore.users?.map((item) => (
							<Table.Row key={item.id}>
								<Table.Cell>{item.firstName}</Table.Cell>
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
		</>
	);
})

export default UsersTable;