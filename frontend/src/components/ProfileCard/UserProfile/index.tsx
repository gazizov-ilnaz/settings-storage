import React, {type ChangeEventHandler, type FC, useState} from "react";
import {LuRefreshCcw} from "react-icons/lu";
import {Button, Field, Fieldset, Input} from "@chakra-ui/react";
import CustomDialog from "@/components/CustomDialog";
import type {IUserProfileProps} from "@/components/ProfileCard/UserProfile/types.ts";
import {observer} from "mobx-react-lite";
import {useStore} from "@/stores/rootStore.ts";

const UserProfile: FC<IUserProfileProps> = observer((props) => {
	const {userStore} = useStore();

	const [newFirstName, setNewFirstName] = useState<string>('');
	const [newLastName, setNewLastName] = useState<string>('');

	const changeFirstName: ChangeEventHandler<HTMLInputElement> = (e) => {
		setNewFirstName(e.target.value);
	}

	const changeLastName: ChangeEventHandler<HTMLInputElement> = (e) => {
		setNewLastName(e.target.value);
	}

	const handleSave = async () => {
		if (!userStore.currentUser) return;

		await userStore.updateCurrentUser({
			...userStore.currentUser,
			firstName: `${newFirstName ? newFirstName : userStore.currentUser.firstName}`,
			lastName: `${newLastName ? newLastName : userStore.currentUser.lastName}`,
		});
	}

	return (
		<>
			<CustomDialog
				title="User Profile"
				useDialogReturn={props.userProfileDialog}
				saveButtonParms={{
					onClick: handleSave,
					text: "Edit"
				}}
			>
				<Button
					variant="ghost"
					onClick={() => userStore.getCurrentUser()}
				>
					<LuRefreshCcw size={24}/>
				</Button>
				<Fieldset.Root size="lg" maxW="md">
					<Fieldset.Content>
						<Field.Root>
							<Field.Label>Email</Field.Label>
							<Input
								name="email"
								inputMode="email"
								defaultValue={userStore.currentUser?.email}
							/>
						</Field.Root>
						<Field.Root>
							<Field.Label>Login</Field.Label>
							<Input
								name="login"
								defaultValue={userStore.currentUser?.login}
							/>
						</Field.Root>
						<Field.Root>
							<Field.Label>Role</Field.Label>
							<Input
								name="role"
								defaultValue={userStore.currentUser?.role}
							/>
						</Field.Root>
						<Field.Root>
							<Field.Label>First Name</Field.Label>
							<Input
								name="firstName"
								defaultValue={userStore.currentUser?.firstName}
								onChange={changeFirstName}
							/>
						</Field.Root>
						<Field.Root>
							<Field.Label>Last Name</Field.Label>
							<Input
								name="lastName"
								defaultValue={userStore.currentUser?.lastName}
								onChange={changeLastName}
							/>
						</Field.Root>
					</Fieldset.Content>
				</Fieldset.Root>
			</CustomDialog>
		</>
	);
})

export default UserProfile;