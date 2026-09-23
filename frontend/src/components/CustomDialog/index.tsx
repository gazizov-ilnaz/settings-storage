import {Button, CloseButton, Dialog, Portal, Text} from "@chakra-ui/react"
import type {ICustomDialogProps} from "@/components/CustomDialog/types.ts";
import type {FC} from "react";
import {useState} from "react";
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

	const [isSaving, setIsSaving] = useState(false);

	const handleClick = async () => {
		if (isSaving) return;

		setIsSaving(true);

		try {
			if (saveButtonParms?.onClick) {
				await saveButtonParms.onClick();
			}
		} finally {
			setIsSaving(false);
			useDialogReturn.setOpen(false);
		}
	}

	return (
		<Dialog.RootProvider value={useDialogReturn}>
			<Portal>
				<Dialog.Backdrop
					bg="blackAlpha.400"
					backdropFilter="blur(4px)"
				/>
				<Dialog.Positioner>
					<Dialog.Content
						shadow="lg"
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
										disabled={isSaving}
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