import React, {type FC} from "react";
import {observer} from "mobx-react-lite";
import {Button, Spinner} from "@chakra-ui/react";
import {LuLoaderCircle, LuRefreshCw} from "react-icons/lu";
import type {IButtonRefreshProps} from "@/components/ButtonRefresh/types.ts";

export const ButtonRefresh: FC<IButtonRefreshProps> = observer((props) => {
	const {
		onClick,
		isLoading,
		...rest
	} = props;
	return (
		<Button
			onClick={onClick}
			disabled={isLoading}
			{...rest}
		>
			{isLoading ?
				<Spinner asChild borderWidth="0">
					<LuLoaderCircle size={24}/>
				</Spinner>
				:
				<LuRefreshCw size={24}/>
			}
		</Button>
	);
});