import {render, screen} from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import {describe, expect, it} from 'vitest'
import App from '@/App.tsx'

describe('App', () => {
	it('renders the main tabs and the guest profile action', () => {
		render(<App/>)

		expect(screen.getByRole('tab', {name: /applications/i})).toBeInTheDocument()
		expect(screen.getByRole('tab', {name: /administration/i})).toBeInTheDocument()
		expect(screen.getByRole('button', {name: /login \/ register/i})).toBeInTheDocument()
	})

	it('switches to the administration tab', async () => {
		const user = userEvent.setup()

		render(<App/>)
		await user.click(screen.getByRole('tab', {name: /administration/i}))

		expect(await screen.findByText('No users found.')).toBeInTheDocument()
	})

	it('shows the empty applications state by default', () => {
		render(<App/>)

		expect(screen.getByText('No applications yet. Click + to create one.')).toBeInTheDocument()
	})
})
