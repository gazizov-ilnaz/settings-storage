import {screen, waitFor} from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import {describe, expect, it, vi} from 'vitest'
import ApplicationsTable from '@/components/ApplicationsTable'
import {RootStore} from '@/stores/rootStore.ts'
import {makeApplication} from '@/test/fixtures.ts'
import {renderWithStore} from '@/test/renderWithStore.tsx'

describe('ApplicationsTable', () => {
	it('shows the empty state when there are no applications', () => {
		renderWithStore(<ApplicationsTable/>, new RootStore())

		expect(screen.getByText('No applications yet. Click + to create one.')).toBeInTheDocument()
	})

	it('renders the application list', () => {
		const store = new RootStore()
		store.applicationsStore.applications = [
			makeApplication({id: 1, name: 'App 1'}),
			makeApplication({id: 2, name: 'App 2'}),
		]

		renderWithStore(<ApplicationsTable/>, store)

		expect(screen.getByText('App 1')).toBeInTheDocument()
		expect(screen.getByText('App 2')).toBeInTheDocument()
	})

	it('selects an application on click', async () => {
		const user = userEvent.setup()
		const store = new RootStore()
		const application = makeApplication({id: 1, name: 'App 1'})
		store.applicationsStore.applications = [application]
		const selectApplication = vi.spyOn(store.applicationsStore, 'selectApplication')

		renderWithStore(<ApplicationsTable/>, store)
		await user.click(screen.getByText('App 1'))

		expect(selectApplication).toHaveBeenCalledWith(application)
	})

	it('creates an application from the dialog', async () => {
		const user = userEvent.setup()
		const store = new RootStore()
		const saveApplication = vi.spyOn(store.applicationsStore, 'saveApplication').mockResolvedValue(undefined)

		renderWithStore(<ApplicationsTable/>, store)

		await user.click(screen.getByRole('button', {name: 'Add application'}))
		await user.type(await screen.findByPlaceholderText('Application name'), 'New app')
		await user.click(screen.getByRole('button', {name: 'Create'}))

		expect(store.applicationsStore.newApplicationName).toBe('New app')
		expect(saveApplication).toHaveBeenCalledTimes(1)
	})

	it('reloads applications on refresh', async () => {
		const user = userEvent.setup()
		const store = new RootStore()
		const getAllApplications = vi.spyOn(store.applicationsStore, 'getAllApplications').mockResolvedValue(undefined)

		renderWithStore(<ApplicationsTable/>, store)
		await user.click(screen.getByRole('button', {name: 'Refresh applications'}))

		await waitFor(() => {
			expect(getAllApplications).toHaveBeenCalledTimes(1)
		})
	})

	it('loads applications when a user appears', async () => {
		const store = new RootStore()
		const getAllApplications = vi.spyOn(store.applicationsStore, 'getAllApplications').mockResolvedValue(undefined)
		store.userStore.currentUser = {id: 1, login: 'john', email: 'j@e.c', role: 'USER', firstName: 'J', lastName: 'D'}

		renderWithStore(<ApplicationsTable/>, store)

		await waitFor(() => {
			expect(getAllApplications).toHaveBeenCalledTimes(1)
		})
	})
})
