import {useDialog} from '@chakra-ui/react'
import {screen, within} from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import {describe, expect, it} from 'vitest'
import LoginRegistrationDialog from '@/components/ProfileCard/LoginRegistrationDialog'
import {RootStore} from '@/stores/rootStore.ts'
import {renderWithStore} from '@/test/renderWithStore.tsx'

const Harness = () => {
	const dialog = useDialog()

	return (
		<>
			<button onClick={() => dialog.setOpen(true)}>open</button>
			<LoginRegistrationDialog loginRegistrationDialog={dialog}/>
		</>
	)
}

describe('LoginRegistrationDialog', () => {
	it('shows the login form by default', async () => {
		const user = userEvent.setup()

		renderWithStore(<Harness/>, new RootStore())
		await user.click(screen.getByRole('button', {name: 'open'}))

		expect(await screen.findByRole('tab', {name: 'Login'})).toBeInTheDocument()
		const activePanel = screen.getByRole('tabpanel')
		expect(within(activePanel).getByPlaceholderText('login')).toBeInTheDocument()
		expect(within(activePanel).queryByPlaceholderText('example@email.com')).not.toBeInTheDocument()
	})

	it('switches to the registration form', async () => {
		const user = userEvent.setup()

		renderWithStore(<Harness/>, new RootStore())
		await user.click(screen.getByRole('button', {name: 'open'}))
		await user.click(await screen.findByRole('tab', {name: 'Register'}))

		expect(await screen.findByPlaceholderText('example@email.com')).toBeInTheDocument()
	})
})
