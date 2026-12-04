import {screen, waitFor} from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import {describe, expect, it, vi} from 'vitest'
import UsersTable from '@/components/UsersTable'
import {RootStore} from '@/stores/rootStore.ts'
import {makeUser} from '@/test/fixtures.ts'
import {renderWithStore} from '@/test/renderWithStore.tsx'

describe('UsersTable', () => {
	it('shows the empty state when there are no users', () => {
		renderWithStore(<UsersTable/>, new RootStore())

		expect(screen.getByText('No users found.')).toBeInTheDocument()
	})

	it('renders the user list', () => {
		const store = new RootStore()
		store.administrationStore.users = [
			makeUser({id: 1, firstName: 'John', lastName: 'Doe', login: 'john', email: 'john@example.com', role: 'USER'}),
			makeUser({id: 2, firstName: 'Jane', lastName: 'Roe', login: 'jane', email: 'jane@example.com', role: 'ADMIN'}),
		]

		renderWithStore(<UsersTable/>, store)

		expect(screen.getByText('John Doe')).toBeInTheDocument()
		expect(screen.getByText('jane@example.com')).toBeInTheDocument()
		expect(screen.getByText('ADMIN')).toBeInTheDocument()
	})

	it('loads users when a current user appears', async () => {
		const store = new RootStore()
		const getAllUsers = vi.spyOn(store.administrationStore, 'getAllUsers').mockResolvedValue(undefined)
		store.userStore.currentUser = makeUser()

		renderWithStore(<UsersTable/>, store)

		await waitFor(() => {
			expect(getAllUsers).toHaveBeenCalledTimes(1)
		})
	})

	it('deletes the selected user from the dialog', async () => {
		const user = userEvent.setup()
		const store = new RootStore()
		const target = makeUser({id: 2, firstName: 'Jane', lastName: 'Roe'})
		store.administrationStore.users = [target]
		const deleteUser = vi.spyOn(store.administrationStore, 'deleteUser').mockResolvedValue(undefined)

		renderWithStore(<UsersTable/>, store)

		await user.click(screen.getByRole('button', {name: 'Actions'}))
		await user.click(await screen.findByText('Delete'))

		expect(store.administrationStore.selectedUser).toEqual(target)

		await user.click(screen.getByRole('button', {name: 'Delete'}))

		expect(deleteUser).toHaveBeenCalledTimes(1)
	})

	it('reloads users on refresh', async () => {
		const user = userEvent.setup()
		const store = new RootStore()
		const getAllUsers = vi.spyOn(store.administrationStore, 'getAllUsers').mockResolvedValue(undefined)

		renderWithStore(<UsersTable/>, store)
		await user.click(screen.getByRole('button', {name: 'Refresh users'}))

		await waitFor(() => {
			expect(getAllUsers).toHaveBeenCalledTimes(1)
		})
	})
})
