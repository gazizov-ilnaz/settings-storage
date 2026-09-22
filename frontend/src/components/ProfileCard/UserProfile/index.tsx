import React, {type ChangeEventHandler, type FC, useEffect, useState} from "react";
import {Field, Fieldset, Input} from "@chakra-ui/react";
import CustomDialog from "@/components/CustomDialog";
import type {IUserProfileProps} from "@/components/ProfileCard/UserProfile/types.ts";
import {observer} from "mobx-react-lite";
import {useStore} from "@/stores/rootStore.ts";

const UserProfile: FC<IUserProfileProps> = observer((props) => {
	const {userStore} = useStore();

	const [newFirstName, setNewFirstName] = useState<string>('');
	const [newLastName, setNewLastName] = useState<string>('');

	useEffect(() => {
		if (props.userProfileDialog.open && userStore.currentUser) {
			setNewFirstName(userStore.currentUser.firstName ?? '');
			setNewLastName(userStore.currentUser.lastName ?? '');
		}
	}, [props.userProfileDialog.open, userStore.currentUser]);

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
				<Fieldset.Root size="lg" maxW="md">
					<Fieldset.Content>
					<Field.Root>
						<Field.Label>Email</Field.Label>
						<Input
							name="email"
							inputMode="email"
							value={userStore.currentUser?.email ?? ''}
							readOnly
							opacity={0.6}
						/>
					</Field.Root>
					<Field.Root>
						<Field.Label>Login</Field.Label>
						<Input
							name="login"
							value={userStore.currentUser?.login ?? ''}
							readOnly
							opacity={0.6}
						/>
					</Field.Root>
					<Field.Root>
						<Field.Label>Role</Field.Label>
						<Input
							name="role"
							value={userStore.currentUser?.role ?? ''}
							readOnly
							opacity={0.6}
						/>
					</Field.Root>
						<Field.Root>
							<Field.Label>First Name</Field.Label>
							<Input
								name="firstName"
								value={newFirstName}
								onChange={changeFirstName}
							/>
						</Field.Root>
						<Field.Root>
							<Field.Label>Last Name</Field.Label>
							<Input
								name="lastName"
								value={newLastName}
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