import React from "react";
import {RootStore, StoreContext} from "./rootStore";

export function StoreProvider({children,}: { children: React.ReactNode }) {
	const store = React.useMemo(() => new RootStore(), []);

	return (
		<StoreContext.Provider value={store}>
			{children}
		</StoreContext.Provider>
	);
}