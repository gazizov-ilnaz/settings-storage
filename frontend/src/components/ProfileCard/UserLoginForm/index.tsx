import React, {type ChangeEventHandler, type FC, useState} from "react";
import {Button, Field, Input, InputGroup, Stack} from "@chakra-ui/react";
import type {IUserLoginFormProps} from "@/components/ProfileCard/UserLoginForm/types.ts";
import {observer} from "mobx-react-lite";
import {useStore} from "@/stores/rootStore.ts";
import {MorphIcon} from "morphicons/react";
import {Eye, EyeOff} from "lucide";

const UserLoginForm: FC<IUserLoginFormProps> = observer((props) => {
	const {accountStore} = useStore();

	const [login, setLogin] = useState<string | undefined>(undefined);
	const [password, setPassword] = useState<string | undefined>(undefined);
	const [showPassword, setShowPassword] = useState(false);

	const changeLogin: ChangeEventHandler<HTMLInputElement> = (e) => {
		setLogin(e.target.value);
	}

	const changePassword: ChangeEventHandler<HTMLInputElement> = (e) => {
		setPassword(e.target.value);
	}

	const handleLoginSubmit = async (e: React.SubmitEvent) => {
		e.preventDefault();

		if (!login || !password) return;

		await accountStore.loginUser(login, password);
		props.onSave();
	}

	return (
		<>
			<form onSubmit={handleLoginSubmit}>
				<Stack gap="4" mt="4">
					<Field.Root required>
						<Field.Label>Login</Field.Label>
						<Input
							name="Login"
							type="text"
							placeholder="login"
							onChange={changeLogin}
						/>
					</Field.Root>
					<Field.Root required>
						<Field.Label>Password</Field.Label>
						<InputGroup
							width="100%"
							endElement={
								<Button
									aria-label={showPassword ? "Hide password" : "Show password"}
									variant="ghost"
									size="sm"
									onClick={() => setShowPassword(!showPassword)}
									padding="0"
								>
									<MorphIcon icon={showPassword ? EyeOff : Eye}/>
								</Button>
							}
						>
							<Input
								name="Password"
								type={showPassword ? "text" : "password"}
								placeholder="••••••••"
								onChange={changePassword}
							/>
						</InputGroup>
					</Field.Root>

					<Button type="submit" colorPalette="blue" width="100%" mt="2">
						Login
					</Button>
				</Stack>
			</form>
		</>
	);
})

export default UserLoginForm;