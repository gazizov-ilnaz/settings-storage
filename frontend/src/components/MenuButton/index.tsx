import {LuSquarePen, LuTrash} from "react-icons/lu";
import type {IMenuButtonProps} from "@/components/MenuButton/types.ts";
import {Portal, Menu, Theme, IconButton} from "@chakra-ui/react";
import {useTheme} from "next-themes";
import {observer} from "mobx-react-lite";
import {Ellipsis, ChevronDown} from "lucide";
import {MorphIcon} from "morphicons/react";
import * as React from "react";
import {useState} from "react";

const MenuButton = observer(<T, >(props: IMenuButtonProps<T>) => {
	const {
		item,
		isVisible,
		editItem,
		deleteItem,
	} = props;

	const {theme} = useTheme()
	const [menuOpen, setMenuOpen] = useState(false);

	const handleEdit = () => {
		if (editItem) {
			editItem(item);
		}
	}

	const handleDelete = () => {
		if (deleteItem) {
			deleteItem(item);
		}
	}

	return (
		<>
			<Menu.Root
				onOpenChange={() => setMenuOpen(prevState => !prevState)}
			>
				<Menu.Trigger asChild>
					{isVisible && (
						// <Theme hasBackground={true} appearance={theme === "dark" ? "dark" : "light"}>
							<IconButton variant="ghost">
								<MorphIcon icon={menuOpen ? ChevronDown : Ellipsis}/>
							</IconButton>
						// </Theme>
					)}
				</Menu.Trigger>
				<Portal>
					<Menu.Positioner>
						<Menu.Content>
							{editItem && (
								<Menu.Item
									value="edit"
									onClick={handleEdit}
								>
									<LuSquarePen/>
									Edit
								</Menu.Item>
							)}
							{deleteItem && (
								<Menu.Item
									value="delete"
									color="fg.error"
									_hover={{bg: "bg.error", color: "fg.error"}}
									onClick={handleDelete}
								>
									<LuTrash/>
									Delete
								</Menu.Item>
							)}
						</Menu.Content>
					</Menu.Positioner>
				</Portal>
			</Menu.Root>
		</>
	)
})

export default MenuButton;