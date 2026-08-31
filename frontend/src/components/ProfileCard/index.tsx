import React, {useCallback, useEffect} from "react";
import {Avatar, Button, Menu, Portal, useDialog} from "@chakra-ui/react";
import UserProfile from "@/components/ProfileCard/UserProfile/index.tsx";
import {LuLogIn, LuLogOut, LuSquarePen} from "react-icons/lu";
import {observer} from "mobx-react-lite";
import {useStore} from "@/stores/rootStore.ts";
import LoginRegistrationDialog from "@/components/ProfileCard/LoginRegistrationDialog";

const ProfileCard = observer(() => {
	const {userStore} = useStore();

	const getCurrentUser = useCallback(async () => {
		await userStore.getCurrentUser();
	}, [userStore]);

	useEffect(() => {
		getCurrentUser();
	}, [])

	const loginRegistrationDialog = useDialog();
	const userProfileDialog = useDialog();

	return (
		<>
			<LoginRegistrationDialog
				loginRegistrationDialog={loginRegistrationDialog}
			/>
			<UserProfile
				userProfileDialog={userProfileDialog}
			/>
			{!userStore.currentUser && (
				<>
					<Button
						variant="ghost"
						onClick={() => loginRegistrationDialog.setOpen(true)}
					>
						<LuLogIn size={24}/>
						Login / Register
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
										onClick={async () => {
											await userStore.logoutUser();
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