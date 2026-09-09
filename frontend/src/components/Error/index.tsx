import React from "react";
import {observer} from "mobx-react-lite";
import {Alert, Stack, CloseButton, Box, Button} from "@chakra-ui/react";
import {useStore} from "@/stores/rootStore.ts";

export const Error = observer(() => {
	const {errorStore} = useStore();

	return (
		<Box
			position="fixed"
			top="4"
			right="4"
			zIndex="9999"
			width="100%"
			maxWidth="400px"
			display="flex"
			flexDirection="column"
		>
			<Stack
				gap="3"
				paddingRight="3"
			>
				{errorStore.errors && errorStore.errors.length > 1 && (
					<Button
						size="sm"
						variant="ghost"
						colorPalette="red"
						alignSelf="flex-end"
						marginBottom="2"
						onClick={() => errorStore.clearAll()}
					>
						Close All ({errorStore.errors.length})
					</Button>
				)}
			</Stack>
			<Stack
				gap="3"
				maxHeight="90vh"
				overflowY="auto"
				paddingRight="2"
				scrollbarWidth="thin"
				scrollbarColor="rgba(0, 0, 0, 0.2) transparent"
			>
				{errorStore.errors?.map((error) => (
					<Alert.Root
						key={error.id}
						status={error.status}
						variant="surface"
					>
						<Alert.Indicator/>
						<Alert.Content flex="1">
							<Alert.Title>
								{error.status.toUpperCase()}
							</Alert.Title>
							<Alert.Description whiteSpace="pre-line">
								{error.message}
							</Alert.Description>
						</Alert.Content>
						<CloseButton
							onClick={() => errorStore.clearError(error.id)}
						/>
					</Alert.Root>
				))}
			</Stack>
		</Box>
	);
});