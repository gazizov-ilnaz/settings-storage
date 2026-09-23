import type {ReactNode} from "react";
import type {UseDialogReturn} from "@chakra-ui/react";

export interface ICustomDialogProps {
	title: string;
	useDialogReturn: UseDialogReturn;
	onCancelButton?: ReactNode;
	onSaveButton?: ReactNode;
	saveButtonParms?: ISaveButtonParms;
	children: ReactNode;
	noFooter?: boolean;
}

interface ISaveButtonParms {
	variant?:  "solid" | "subtle" | "surface" | "outline" | "ghost" | "plain";
	colorPalette?: string,
	onClick: () => Promise<void>;
	text?: string;
}