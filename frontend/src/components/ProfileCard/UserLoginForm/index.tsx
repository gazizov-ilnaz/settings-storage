import React, {type ChangeEventHandler, type FC, useState} from "react";
import {Field, Fieldset, Input} from "@chakra-ui/react";
import CustomDialog from "@/components/CustomDialog";
import type {IUserLoginFormProps} from "@/components/ProfileCard/UserLoginForm/types.ts";
import {observer} from "mobx-react-lite";
import {useStore} from "@/stores/rootStore.ts";

const UserLoginForm: FC<IUserLoginFormProps> = observer((props) => {
	const {userStore} = useStore();

	const [login, setLogin] = useState<string | undefined>(undefined);
	const [password, setPassword] = useState<string | undefined>(undefined);

	const changeLogin: ChangeEventHandler<HTMLInputElement> = (e) => {
		setLogin(e.target.value);
	}

	const changePassword: ChangeEventHandler<HTMLInputElement> = (e) => {
		setPassword(e.target.value);
	}

	const handleSave = async () => {
		if (!login || !password) return;

		await userStore.loginUser(login, password);
	}

	return (
		<>
			<CustomDialog
				title="Login"
				useDialogReturn={props.userLoginDialog}
				saveButtonParms={{
					onClick: handleSave,
					text: "Login"
				}}
			>
				<Fieldset.Root size="md" maxW="md">
					<Fieldset.Content>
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

export default UserLoginForm;