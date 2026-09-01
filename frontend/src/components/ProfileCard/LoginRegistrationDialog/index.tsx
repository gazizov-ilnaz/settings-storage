import React, {type FC} from "react";
import {Tabs} from "@chakra-ui/react";
import CustomDialog from "@/components/CustomDialog";
import {observer} from "mobx-react-lite";
import type {ILoginRegistrationDialog} from "@/components/ProfileCard/LoginRegistrationDialog/types.ts";
import UserRegistrationForm from "@/components/ProfileCard/UserRegistrationForm";
import UserLoginForm from "@/components/ProfileCard/UserLoginForm";

const LoginRegistrationDialog: FC<ILoginRegistrationDialog> = observer((props) => {
	return (
		<>
			<CustomDialog
				title=""
				useDialogReturn={props.loginRegistrationDialog}
				noFooter
			>
				<Tabs.Root
					defaultValue="login"
					variant="enclosed"
					fitted
				>
					<Tabs.List>
						<Tabs.Trigger value="login">
							Login
						</Tabs.Trigger>
						<Tabs.Trigger value="register">
							Register
						</Tabs.Trigger>
					</Tabs.List>

					<Tabs.Content value="login">
						<UserLoginForm
							onSave={() => props.loginRegistrationDialog.setOpen(false)}
						/>
					</Tabs.Content>
					<Tabs.Content value="register">
						<UserRegistrationForm
							onSave={() => props.loginRegistrationDialog.setOpen(false)}
						/>
					</Tabs.Content>
				</Tabs.Root>
			</CustomDialog>
		</>
	);
})

export default LoginRegistrationDialog;