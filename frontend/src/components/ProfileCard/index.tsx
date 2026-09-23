import React, {useCallback, useEffect} from "react";
import {Avatar, Box, Button, Menu, Portal, useDialog} from "@chakra-ui/react";
import UserProfile from "@/components/ProfileCard/UserProfile/index.tsx";
import {LuLogIn, LuLogOut, LuSquarePen} from "react-icons/lu";
import {observer} from "mobx-react-lite";
import {useStore} from "@/stores/rootStore.ts";
import LoginRegistrationDialog from "@/components/ProfileCard/LoginRegistrationDialog";
import {ColorModeButton} from "@/chakraUI/color-mode.tsx";
import {getToken} from "@/requests/MainRequest.ts";

const colorPalette = ["blue", "purple", "green", "orange"];

const colorOfAvatar = (name: string) => {
	const index = name.charCodeAt(0) % colorPalette.length;
	return colorPalette[index];
}

const ProfileCard = observer(() => {
	const {userStore, accountStore} = useStore();

	const getCurrentUser = useCallback(async () => {
		await userStore.getCurrentUser();
	}, [userStore]);

	useEffect(() => {
		if (getToken() && !userStore.fetcher.isLoading) {
			getCurrentUser();
		}
	}, []);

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
			<ColorModeButton/>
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
							<Button variant="ghost" padding="0 10px 0 0">
								<Box bg="bg" shadow="md" borderRadius="md">
									<Avatar.Root
										colorPalette={colorOfAvatar(userStore.currentUser.firstName)}
										shape="rounded"
										size="sm"
									>
										<Avatar.Fallback/>
									</Avatar.Root>
								</Box>
								<Box>
									{`${userStore.currentUser.firstName} ${userStore.currentUser.lastName}`}
								</Box>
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
										value="logout"
										onClick={async () => {
											await accountStore.logoutUser();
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