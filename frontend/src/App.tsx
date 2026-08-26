import {LuFolder, LuUserRoundCog} from "react-icons/lu";
import {Provider} from "@/chakraUI/provider.tsx";
import {Container, Tabs} from "@chakra-ui/react";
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
					<Tabs.Root defaultValue="Applications">
						<Tabs.List>
							<Tabs.Trigger value="Applications">
								<LuFolder size={18}/>
								Applications
							</Tabs.Trigger>
							<Tabs.Trigger value="Administration">
								<LuUserRoundCog size={18}/>
								Administration
							</Tabs.Trigger>
							<ColorModeButton/>
							<ProfileCard/>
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