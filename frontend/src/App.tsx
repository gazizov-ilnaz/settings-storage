import {LuFolder, LuUserRoundCog} from "react-icons/lu";
import {Provider} from "@/chakraUI/provider.tsx";
import {Box, Container, Flex, Tabs} from "@chakra-ui/react";
import ApplicationsPage from "@/pages/ApplicationsPage";
import AdministrationPage from "@/pages/AdministrationPage";
import ProfileCard from "@/components/ProfileCard";
import {ColorModeButton} from "@/chakraUI/color-mode.tsx";
import React from "react";
import {StoreProvider} from "@/stores/provider.tsx";
import {Error} from "@/components/Error";

const App = () => {
	return (
		<StoreProvider>
			<Provider>
				<Container maxW="900px" padding="0">
					<Error/>
					<Tabs.Root
						defaultValue="Applications"
						variant="enclosed"
						fitted
						css={{
							"--tabs-indicator-bg": "colors.gray.subtle",
							"--tabs-indicator-shadow": "shadows.xs",
						}}
					>
						<Tabs.List>
							<Tabs.Trigger value="Applications">
								<LuFolder size={18}/>
								Applications
							</Tabs.Trigger>
							<Tabs.Trigger value="Administration">
								<LuUserRoundCog size={18}/>
								Administration
							</Tabs.Trigger>
							<Tabs.Indicator />
							<Flex width="50%" justify="flex-end">
								<Box margin="initial">
									<ColorModeButton/>
									<ProfileCard/>
								</Box>
							</Flex>
						</Tabs.List>
						<Tabs.Content value="Applications">
							<ApplicationsPage/>
						</Tabs.Content>
						<Tabs.Content value="Administration">
							<AdministrationPage/>
						</Tabs.Content>
					</Tabs.Root>
				</Container>
			</Provider>
		</StoreProvider>
	);
}

export default App