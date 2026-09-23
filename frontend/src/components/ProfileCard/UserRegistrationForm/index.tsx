import React, {type ChangeEventHandler, type FC, useState} from "react";
import {Button, Field, Input, InputGroup, Stack} from "@chakra-ui/react";
import type {IUserRegistrationFormProps} from "@/components/ProfileCard/UserRegistrationForm/types.ts";
import {observer} from "mobx-react-lite";
import {useStore} from "@/stores/rootStore.ts";
import {MorphIcon} from "morphicons/react";
import {EyeOff, Eye} from "lucide";

const UserRegistrationForm: FC<IUserRegistrationFormProps> = observer((props) => {
	const {accountStore} = useStore();

	const [email, setEmail] = useState<string | undefined>(undefined);
	const [login, setLogin] = useState<string | undefined>(undefined);
	const [password, setPassword] = useState<string | undefined>(undefined);
	const [showPassword, setShowPassword] = useState(false);

	const changeEmail: ChangeEventHandler<HTMLInputElement> = (e) => {
		setEmail(e.target.value);
	}

	const changeLogin: ChangeEventHandler<HTMLInputElement> = (e) => {
		setLogin(e.target.value);
	}

	const changePassword: ChangeEventHandler<HTMLInputElement> = (e) => {
		setPassword(e.target.value);
	}

	const handleRegisterSubmit = async (e: React.SubmitEvent) => {
		e.preventDefault();

		if (!email || !login || !password) return;

		await accountStore.registerUser(email, login, password);
		props.onSave();
	}

	return (
		<>
			<form onSubmit={handleRegisterSubmit}>
				<Stack gap="4" mt="4">
					<Field.Root required>
						<Field.Label>Email</Field.Label>
						<Input
							name="Email"
							type="email"
							placeholder="example@email.com"
							onChange={changeEmail}
						/>
					</Field.Root>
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
								placeholder="Minimum 2 characters"
								minLength={2}
								onChange={changePassword}
							/>
						</InputGroup>
					</Field.Root>

					<Button type="submit" colorPalette="green" width="100%" mt="2">
						Register
					</Button>
				</Stack>
			</form>
		</>
	);
})

export default UserRegistrationForm;