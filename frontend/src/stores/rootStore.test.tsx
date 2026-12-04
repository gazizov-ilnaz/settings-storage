import {render, renderHook, screen} from '@testing-library/react'
import type {ReactNode} from 'react'
import {describe, expect, it} from 'vitest'
import {RootStore, StoreContext, useStore} from '@/stores/rootStore.ts'
import {StoreProvider} from '@/stores/provider.tsx'

describe('RootStore', () => {
	it('initialises every store', () => {
		const store = new RootStore()

		expect(store.userStore).toBeDefined()
		expect(store.accountStore).toBeDefined()
		expect(store.administrationStore).toBeDefined()
		expect(store.applicationsStore).toBeDefined()
		expect(store.settingsStore).toBeDefined()
		expect(store.errorStore).toBeDefined()
	})

	it('recreates the stores when init runs again', () => {
		const store = new RootStore()
		const previousUserStore = store.userStore

		store.init()

		expect(store.userStore).not.toBe(previousUserStore)
	})

	it('useStore returns the store from context', () => {
		const store = new RootStore()
		const wrapper = ({children}: { children: ReactNode }) => (
			<StoreContext.Provider value={store}>{children}</StoreContext.Provider>
		)

		const {result} = renderHook(() => useStore(), {wrapper})

		expect(result.current).toBe(store)
	})

	it('useStore throws without a provider', () => {
		expect(() => renderHook(() => useStore())).toThrow(/RootStoreProvider/)
	})

	it('StoreProvider supplies a store to children', () => {
		const Consumer = () => {
			const store = useStore()
			return <span>{store.errorStore ? 'store ready' : 'no store'}</span>
		}

		render(
			<StoreProvider>
				<Consumer/>
			</StoreProvider>,
		)

		expect(screen.getByText('store ready')).toBeInTheDocument()
	})
})
