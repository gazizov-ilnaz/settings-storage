import {Button, CloseButton, Dialog, Portal, Text} from "@chakra-ui/react"
import type {ICustomDialogProps} from "@/components/CustomDialog/types.ts";
import type {FC} from "react";
import {observer} from "mobx-react-lite";

const CustomDialog: FC<ICustomDialogProps> = observer((props) => {
	const {
		title,
		useDialogReturn,
		onCancelButton,
		onSaveButton,
		saveButtonParms,
		children,
		noFooter,
	} = props;

	const handleClick = () => {
		if (saveButtonParms?.onClick) {
			saveButtonParms.onClick();
		}

		useDialogReturn.setOpen(false);
	}

	return (
		<Dialog.RootProvider value={useDialogReturn}>
			<Portal>
				<Dialog.Backdrop
					bg="rgba(72, 55, 55, 0.15)"
					backdropFilter="blur(4px)"
				/>
				<Dialog.Positioner>
					<Dialog.Content
						boxShadow="0 4px 12px rgba(72, 55, 55, 0.15)"
					>
						<Dialog.CloseTrigger asChild>
							<CloseButton size="sm"/>
						</Dialog.CloseTrigger>
						<Dialog.Header paddingBottom="md">
							<Dialog.Title fontWeight="700">
								<Text>{title}</Text>
							</Dialog.Title>
						</Dialog.Header>
						<Dialog.Body gap="md">
							{children}
						</Dialog.Body>
						{!noFooter && (
							<Dialog.Footer gap="md" paddingTop="lg" borderTopWidth="1px">
								{onCancelButton ?
									onCancelButton
									:
									<Dialog.ActionTrigger asChild>
										<Button variant="outline">
											<Text>Cancel</Text>
										</Button>
									</Dialog.ActionTrigger>
								}
								{onSaveButton ?
									onSaveButton
									:
									<Button
										variant={saveButtonParms?.variant ? saveButtonParms?.variant : "solid"}
										colorPalette={saveButtonParms?.colorPalette ? saveButtonParms?.colorPalette : "blue"}
										onClick={handleClick}
									>
										<Text>{saveButtonParms?.text ? saveButtonParms.text : "Save"}</Text>
									</Button>
								}
							</Dialog.Footer>
						)}
					</Dialog.Content>
				</Dialog.Positioner>
			</Portal>
		</Dialog.RootProvider>
	)
});

export default CustomDialog;