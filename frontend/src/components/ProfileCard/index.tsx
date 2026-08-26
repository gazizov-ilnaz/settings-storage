import React, {useCallback, useEffect} from "react";
import {Avatar, Button, Menu, Portal, useDialog} from "@chakra-ui/react";
import UserProfile from "@/components/ProfileCard/UserProfile/index.tsx";
import {LuLogIn, LuLogOut, LuSquarePen} from "react-icons/lu";
import UserRegistrationForm from "@/components/ProfileCard/UserRegistrationForm";
import UserLoginForm from "@/components/ProfileCard/UserLoginForm";
import {observer} from "mobx-react-lite";
import {useStore} from "@/stores/rootStore.ts";

const ProfileCard = observer(() => {
	const {userStore} = useStore();

	const getCurrentUser = useCallback(async () => {
		await userStore.getCurrentUser();
	}, []);

	useEffect(() => {
		getCurrentUser();
	}, [])

	const userRegistrationDialog = useDialog();
	const userLoginDialog = useDialog();
	const userProfileDialog = useDialog();

	return (
		<>
			<UserRegistrationForm
				userRegistrationDialog={userRegistrationDialog}
			/>
			<UserLoginForm
				userLoginDialog={userLoginDialog}
			/>
			<UserProfile
				userProfileDialog={userProfileDialog}
			/>
			{!userStore.currentUser && (
				<>
					<Button
						variant="ghost"
						onClick={() => userRegistrationDialog.setOpen(true)}
					>
						<LuLogIn size={24}/>
						Register
					</Button>
					<Button
						variant="ghost"
						onClick={() => userLoginDialog.setOpen(true)}
					>
						<LuLogIn size={24}/>
						Login
					</Button>
				</>
			)}
			{userStore.currentUser && (
				<>
					<Menu.Root>
						<Menu.Trigger asChild>
							<Button variant="ghost">
								<Avatar.Root>
									<Avatar.Fallback name={userStore.currentUser.firstName}/>
								</Avatar.Root>
								{`${userStore.currentUser.firstName} ${userStore.currentUser.lastName}`}
							</Button>
						</Menu.Trigger>
						<Portal>
							<Menu.Positioner>
								<Menu.Content>
									<Menu.Item
										value="edit"
										onClick={() => userProfileDialog.setOpen(true)}
									>
										<LuSquarePen/>
										Edit Profile
									</Menu.Item>
									<Menu.Item
										value="delete"
										color="fg.error"
										_hover={{bg: "bg.error", color: "fg.error"}}
										onClick={() => {
											userStore.logoutUser();
										}}
									>
										<LuLogOut/>
										Logout
									</Menu.Item>
								</Menu.Content>
							</Menu.Positioner>
						</Portal>
					</Menu.Root>
				</>
			)}
		</>
	);
})

export default ProfileCard;