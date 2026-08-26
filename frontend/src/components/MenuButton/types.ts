export interface IMenuButtonProps<T> {
	item: T;
	isVisible: boolean;
	editItem?: (item: T) => void;
	deleteItem?: (item: T) => void;
}