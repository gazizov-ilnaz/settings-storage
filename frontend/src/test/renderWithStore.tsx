import type {ReactElement, ReactNode} from 'react'
import {render, type RenderOptions} from '@testing-library/react'
import {RootStore, StoreContext} from '@/stores/rootStore.ts'
import {Provider} from '@/chakraUI/provider.tsx'

export interface RenderWithStoreResult extends ReturnType<typeof render> {
	store: RootStore
}

export function renderWithStore(
	ui: ReactElement,
	store: RootStore = new RootStore(),
	options?: Omit<RenderOptions, 'wrapper'>,
): RenderWithStoreResult {
	const result = render(ui, {
		wrapper: ({children}: {children: ReactNode}) => (
			<StoreContext.Provider value={store}>
				<Provider>{children}</Provider>
			</StoreContext.Provider>
		),
		...options,
	})

	return {...result, store}
}
