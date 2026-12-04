import {screen, waitFor} from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import {describe, expect, it, vi} from 'vitest'
import SettingsTable from '@/components/SettingsTable'
import {RootStore} from '@/stores/rootStore.ts'
import {makeApplication, makeSetting} from '@/test/fixtures.ts'
import {renderWithStore} from '@/test/renderWithStore.tsx'

describe('SettingsTable', () => {
	it('shows the empty state when there are no settings', () => {
		renderWithStore(<SettingsTable/>, new RootStore())

		expect(screen.getByText('No settings yet. Click + to add one.')).toBeInTheDocument()
	})

	it('renders the settings of the selected application', () => {
		const store = new RootStore()
		store.applicationsStore.selectedApplication = makeApplication()
		store.settingsStore.settings = [
			makeSetting({id: 1, name: 'theme', value: 'dark'}),
			makeSetting({id: 2, name: 'locale', value: 'en'}),
		]
		vi.spyOn(store.settingsStore, 'getAllSettings').mockResolvedValue(undefined)

		renderWithStore(<SettingsTable/>, store)

		expect(screen.getByText('theme')).toBeInTheDocument()
		expect(screen.getByText('dark')).toBeInTheDocument()
		expect(screen.getByText('locale')).toBeInTheDocument()
		expect(screen.getByText('en')).toBeInTheDocument()
	})

	it('loads settings when an application is selected', async () => {
		const store = new RootStore()
		store.applicationsStore.selectedApplication = makeApplication()
		const getAllSettings = vi.spyOn(store.settingsStore, 'getAllSettings').mockResolvedValue(undefined)

		renderWithStore(<SettingsTable/>, store)

		await waitFor(() => {
			expect(getAllSettings).toHaveBeenCalledTimes(1)
		})
	})

	it('creates a setting from the dialog', async () => {
		const user = userEvent.setup()
		const store = new RootStore()
		store.applicationsStore.selectedApplication = makeApplication()
		vi.spyOn(store.settingsStore, 'getAllSettings').mockResolvedValue(undefined)
		const createSetting = vi.spyOn(store.settingsStore, 'createSetting').mockResolvedValue(undefined)

		renderWithStore(<SettingsTable/>, store)

		await user.click(screen.getByRole('button', {name: 'Add setting'}))
		await user.type(await screen.findByPlaceholderText('Setting name'), 'theme')
		await user.type(screen.getByPlaceholderText('Setting value'), 'dark')
		await user.click(screen.getByRole('button', {name: 'Create'}))

		expect(store.settingsStore.selectedSetting).toMatchObject({name: 'theme', value: 'dark'})
		expect(createSetting).toHaveBeenCalledTimes(1)
	})

	it('reloads settings on refresh', async () => {
		const user = userEvent.setup()
		const store = new RootStore()
		const getAllSettings = vi.spyOn(store.settingsStore, 'getAllSettings').mockResolvedValue(undefined)

		renderWithStore(<SettingsTable/>, store)
		await user.click(screen.getByRole('button', {name: 'Refresh settings'}))

		await waitFor(() => {
			expect(getAllSettings).toHaveBeenCalledTimes(1)
		})
	})
})
