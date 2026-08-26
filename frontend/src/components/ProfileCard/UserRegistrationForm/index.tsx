import React, {type ChangeEventHandler, type FC, useState} from "react";
import {Field, Fieldset, Input} from "@chakra-ui/react";
import CustomDialog from "@/components/CustomDialog";
import type {IUserRegistrationFormProps} from "@/components/ProfileCard/UserRegistrationForm/types.ts";
import {observer} from "mobx-react-lite";
import {useStore} from "@/stores/rootStore.ts";

const UserRegistrationForm: FC<IUserRegistrationFormProps> = observer((props) => {
	const {userStore} = useStore();

	const [email, setEmail] = useState<string | undefined>(undefined);
	const [login, setLogin] = useState<string | undefined>(undefined);
	const [password, setPassword] = useState<string | undefined>(undefined);

	const changeEmail: ChangeEventHandler<HTMLInputElement> = (e) => {
		setEmail(e.target.value);
	}

	const changeLogin: ChangeEventHandler<HTMLInputElement> = (e) => {
		setLogin(e.target.value);
	}

	const changePassword: ChangeEventHandler<HTMLInputElement> = (e) => {
		setPassword(e.target.value);
	}

	const handleSave = async () => {
		if (!email || !login || !password) return;

		await userStore.registerUser(email, login, password);
	}

	return (
		<>
			<CustomDialog
				title="Registration"
				useDialogReturn={props.userRegistrationDialog}
				saveButtonParms={{
					onClick: handleSave,
					text: "Register"
				}}
			>
				<Fieldset.Root size="md" maxW="md">
					<Fieldset.Content>
						<Field.Root>
							<Field.Label>Email</Field.Label>
							<Input
								name="Email"
								onChange={changeEmail}
							/>
						</Field.Root>
						<Field.Root>
							<Field.Label>Login</Field.Label>
							<Input
								name="Login"
								onChange={changeLogin}
							/>
						</Field.Root>
						<Field.Root>
							<Field.Label>Password</Field.Label>
							<Input
								name="Password"
								onChange={changePassword}
							/>
						</Field.Root>
					</Fieldset.Content>
				</Fieldset.Root>
			</CustomDialog>
		</>
	);
})

export default UserRegistrationForm;