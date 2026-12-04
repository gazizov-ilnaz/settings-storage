import {fireEvent, screen} from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import {describe, expect, it, vi} from 'vitest'
import UserLoginForm from '@/components/ProfileCard/UserLoginForm'
import {RootStore} from '@/stores/rootStore.ts'
import {renderWithStore} from '@/test/renderWithStore.tsx'

describe('UserLoginForm', () => {
	it('submits the entered credentials and calls onSave', async () => {
		const user = userEvent.setup()
		const store = new RootStore()
		const loginUser = vi.spyOn(store.accountStore, 'loginUser').mockResolvedValue(undefined)
		const onSave = vi.fn()

		renderWithStore(<UserLoginForm onSave={onSave}/>, store)

		await user.type(screen.getByPlaceholderText('login'), 'john')
		await user.type(screen.getByPlaceholderText('••••••••'), 'secret')
		await user.click(screen.getByRole('button', {name: 'Login'}))

		expect(loginUser).toHaveBeenCalledWith('john', 'secret')
		expect(onSave).toHaveBeenCalledTimes(1)
	})

	it('does not submit when the fields are empty', () => {
		const store = new RootStore()
		const loginUser = vi.spyOn(store.accountStore, 'loginUser').mockResolvedValue(undefined)
		const onSave = vi.fn()

		const {container} = renderWithStore(<UserLoginForm onSave={onSave}/>, store)

		fireEvent.submit(container.querySelector('form')!)

		expect(loginUser).not.toHaveBeenCalled()
		expect(onSave).not.toHaveBeenCalled()
	})

	it('toggles password visibility', async () => {
		const user = userEvent.setup()
		const store = new RootStore()

		renderWithStore(<UserLoginForm onSave={vi.fn()}/>, store)

		const passwordInput = screen.getByPlaceholderText('••••••••')

		expect(passwordInput).toHaveAttribute('type', 'password')

		await user.click(screen.getByRole('button', {name: 'Show password'}))

		expect(passwordInput).toHaveAttribute('type', 'text')
		expect(screen.getByRole('button', {name: 'Hide password'})).toBeInTheDocument()
	})
})
