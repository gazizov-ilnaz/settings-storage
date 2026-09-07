import type {ButtonProps} from "@chakra-ui/react";

export interface IButtonRefreshProps extends ButtonProps {
	isLoading: boolean;
}