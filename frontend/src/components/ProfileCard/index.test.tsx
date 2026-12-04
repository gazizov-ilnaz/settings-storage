import {screen, waitFor} from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import {describe, expect, it, vi} from 'vitest'
import ProfileCard from '@/components/ProfileCard'
import {RootStore} from '@/stores/rootStore.ts'
import {makeUser} from '@/test/fixtures.ts'
import {renderWithStore} from '@/test/renderWithStore.tsx'

describe('ProfileCard', () => {
	it('shows the login/register button for a guest', () => {
		renderWithStore(<ProfileCard/>, new RootStore())

		expect(screen.getByRole('button', {name: /login \/ register/i})).toBeInTheDocument()
	})

	it('shows the current user name instead of the login button', () => {
		const store = new RootStore()
		store.userStore.currentUser = makeUser({firstName: 'John', lastName: 'Doe'})

		renderWithStore(<ProfileCard/>, store)

		expect(screen.getByText('John Doe')).toBeInTheDocument()
		expect(screen.queryByRole('button', {name: /login \/ register/i})).not.toBeInTheDocument()
	})

	it('loads the current user on mount when a token is stored', async () => {
		localStorage.setItem('Bearer', 'jwt-token')
		const store = new RootStore()
		const getCurrentUser = vi.spyOn(store.userStore, 'getCurrentUser').mockResolvedValue(undefined)

		renderWithStore(<ProfileCard/>, store)

		await waitFor(() => {
			expect(getCurrentUser).toHaveBeenCalledTimes(1)
		})
	})

	it('does not load the current user without a token', () => {
		const store = new RootStore()
		const getCurrentUser = vi.spyOn(store.userStore, 'getCurrentUser').mockResolvedValue(undefined)

		renderWithStore(<ProfileCard/>, store)

		expect(getCurrentUser).not.toHaveBeenCalled()
	})

	it('logs out from the user menu', async () => {
		const user = userEvent.setup()
		const store = new RootStore()
		store.userStore.currentUser = makeUser({firstName: 'John', lastName: 'Doe'})
		const logoutUser = vi.spyOn(store.accountStore, 'logoutUser').mockResolvedValue(undefined)

		renderWithStore(<ProfileCard/>, store)

		await user.click(screen.getByRole('button', {name: /john doe/i}))
		await user.click(await screen.findByText('Logout'))

		expect(logoutUser).toHaveBeenCalledTimes(1)
	})
})
