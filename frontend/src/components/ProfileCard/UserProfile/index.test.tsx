import {useDialog} from '@chakra-ui/react'
import {screen} from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import {describe, expect, it, vi} from 'vitest'
import UserProfile from '@/components/ProfileCard/UserProfile'
import {RootStore} from '@/stores/rootStore.ts'
import {makeUser} from '@/test/fixtures.ts'
import {renderWithStore} from '@/test/renderWithStore.tsx'

const Harness = () => {
	const dialog = useDialog()

	return (
		<>
			<button onClick={() => dialog.setOpen(true)}>open</button>
			<UserProfile userProfileDialog={dialog}/>
		</>
	)
}

describe('UserProfile', () => {
	it('prefills the editable fields from the current user', async () => {
		const user = userEvent.setup()
		const store = new RootStore()
		store.userStore.currentUser = makeUser({firstName: 'John', lastName: 'Doe'})

		renderWithStore(<Harness/>, store)
		await user.click(screen.getByRole('button', {name: 'open'}))

		expect(await screen.findByDisplayValue('John')).toBeInTheDocument()
		expect(screen.getByDisplayValue('Doe')).toBeInTheDocument()
		expect(screen.getByDisplayValue('john@example.com')).toBeInTheDocument()
		expect(screen.getByDisplayValue('john')).toBeInTheDocument()
		expect(screen.getByDisplayValue('USER')).toBeInTheDocument()
	})

	it('saves the edited name and keeps the current user data', async () => {
		const user = userEvent.setup()
		const store = new RootStore()
		const currentUser = makeUser({firstName: 'John', lastName: 'Doe'})
		store.userStore.currentUser = currentUser
		const updateCurrentUser = vi.spyOn(store.userStore, 'updateCurrentUser').mockResolvedValue(undefined)

		renderWithStore(<Harness/>, store)
		await user.click(screen.getByRole('button', {name: 'open'}))

		const firstNameInput = await screen.findByDisplayValue('John')
		await user.clear(firstNameInput)
		await user.type(firstNameInput, 'Jane')
		await user.click(screen.getByRole('button', {name: 'Edit'}))

		expect(updateCurrentUser).toHaveBeenCalledWith({
			...currentUser,
			firstName: 'Jane',
			lastName: 'Doe',
		})
	})

	it('keeps the existing name when an input is cleared', async () => {
		const user = userEvent.setup()
		const store = new RootStore()
		const currentUser = makeUser({firstName: 'John', lastName: 'Doe'})
		store.userStore.currentUser = currentUser
		const updateCurrentUser = vi.spyOn(store.userStore, 'updateCurrentUser').mockResolvedValue(undefined)

		renderWithStore(<Harness/>, store)
		await user.click(screen.getByRole('button', {name: 'open'}))

		const firstNameInput = await screen.findByDisplayValue('John')
		await user.clear(firstNameInput)
		await user.click(screen.getByRole('button', {name: 'Edit'}))

		expect(updateCurrentUser).toHaveBeenCalledWith({
			...currentUser,
			firstName: 'John',
			lastName: 'Doe',
		})
	})
})
