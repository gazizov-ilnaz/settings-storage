import {Button, CloseButton, Dialog, Portal} from "@chakra-ui/react"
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
				<Dialog.Backdrop/>
				<Dialog.Positioner>
					<Dialog.Content>
						<Dialog.CloseTrigger asChild>
							<CloseButton size="sm"/>
						</Dialog.CloseTrigger>
						<Dialog.Header>
							<Dialog.Title>
								{title}
							</Dialog.Title>
						</Dialog.Header>
						<Dialog.Body>
							{children}
						</Dialog.Body>
						{!noFooter && (
							<Dialog.Footer>
								{onCancelButton ?
									onCancelButton
									:
									<Dialog.ActionTrigger asChild>
										<Button variant="outline">Cancel</Button>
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
										{saveButtonParms?.text ? saveButtonParms.text : "Save"}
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