import {fireEvent, screen} from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import {describe, expect, it, vi} from 'vitest'
import UserRegistrationForm from '@/components/ProfileCard/UserRegistrationForm'
import {RootStore} from '@/stores/rootStore.ts'
import {renderWithStore} from '@/test/renderWithStore.tsx'

describe('UserRegistrationForm', () => {
	it('submits the entered data and calls onSave', async () => {
		const user = userEvent.setup()
		const store = new RootStore()
		const registerUser = vi.spyOn(store.accountStore, 'registerUser').mockResolvedValue(undefined)
		const onSave = vi.fn()

		renderWithStore(<UserRegistrationForm onSave={onSave}/>, store)

		await user.type(screen.getByPlaceholderText('example@email.com'), 'john@example.com')
		await user.type(screen.getByPlaceholderText('login'), 'john')
		await user.type(screen.getByPlaceholderText('Minimum 2 characters'), 'secret')
		await user.click(screen.getByRole('button', {name: 'Register'}))

		expect(registerUser).toHaveBeenCalledWith('john@example.com', 'john', 'secret')
		expect(onSave).toHaveBeenCalledTimes(1)
	})

	it('does not submit when the fields are empty', () => {
		const store = new RootStore()
		const registerUser = vi.spyOn(store.accountStore, 'registerUser').mockResolvedValue(undefined)
		const onSave = vi.fn()

		const {container} = renderWithStore(<UserRegistrationForm onSave={onSave}/>, store)

		fireEvent.submit(container.querySelector('form')!)

		expect(registerUser).not.toHaveBeenCalled()
		expect(onSave).not.toHaveBeenCalled()
	})

	it('toggles password visibility', async () => {
		const user = userEvent.setup()
		const store = new RootStore()

		renderWithStore(<UserRegistrationForm onSave={vi.fn()}/>, store)

		const passwordInput = screen.getByPlaceholderText('Minimum 2 characters')

		expect(passwordInput).toHaveAttribute('type', 'password')

		await user.click(screen.getByRole('button', {name: 'Show password'}))

		expect(passwordInput).toHaveAttribute('type', 'text')
		expect(screen.getByRole('button', {name: 'Hide password'})).toBeInTheDocument()
	})
})
