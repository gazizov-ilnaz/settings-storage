import React from "react";
import {observer} from "mobx-react-lite";
import {Alert, Stack, CloseButton, Box, Button, Text} from "@chakra-ui/react";
import {useStore} from "@/stores/rootStore.ts";

export const Error = observer(() => {
	const {errorStore} = useStore();

	const getStatusColor = (status: string) => {
		switch (status.toLowerCase()) {
			case "error":
				return "red";
			case "warning":
				return "yellow";
			case "success":
				return "green";
			default:
				return "transparent";
		}
	};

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
						<Text>[×] Close All ({errorStore.errors.length})</Text>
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
						color={getStatusColor(error.status)}
					>
						<Alert.Content flex="1">
							<Alert.Title>
								<Text
									fontWeight="700"
									marginBottom="xs"
									color={getStatusColor(error.status)}
								>
									[!] {error.status.toUpperCase()}
								</Text>
							</Alert.Title>
							<Alert.Description>
								<Text
									whiteSpace="pre-line"
									fontFamily="mono"
								>
									{error.message}
								</Text>
							</Alert.Description>
						</Alert.Content>
						<CloseButton
							size="sm"
							onClick={() => errorStore.clearError(error.id)}
							flexShrink={0}
						/>
					</Alert.Root>
				))}
			</Stack>
		</Box>
	);
});