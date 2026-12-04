import {screen} from '@testing-library/react'
import {describe, expect, it, vi} from 'vitest'
import ApplicationsPage from '@/pages/ApplicationsPage'
import {RootStore} from '@/stores/rootStore.ts'
import {makeApplication} from '@/test/fixtures.ts'
import {renderWithStore} from '@/test/renderWithStore.tsx'

describe('ApplicationsPage', () => {
	it('does not render the settings table without a selected application', () => {
		renderWithStore(<ApplicationsPage/>, new RootStore())

		expect(screen.getByText('No applications yet. Click + to create one.')).toBeInTheDocument()
		expect(screen.queryByText('No settings yet. Click + to add one.')).not.toBeInTheDocument()
	})

	it('renders the settings table when an application is selected', () => {
		const store = new RootStore()
		store.applicationsStore.selectedApplication = makeApplication()
		vi.spyOn(store.settingsStore, 'getAllSettings').mockResolvedValue(undefined)

		renderWithStore(<ApplicationsPage/>, store)

		expect(screen.getByText('No settings yet. Click + to add one.')).toBeInTheDocument()
	})
})
