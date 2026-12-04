import {screen} from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import {describe, expect, it} from 'vitest'
import {Error} from '@/components/Error'
import {RootStore} from '@/stores/rootStore.ts'
import {renderWithStore} from '@/test/renderWithStore.tsx'

describe('Error', () => {
	it('renders nothing when there are no errors', () => {
		renderWithStore(<Error/>, new RootStore())

		expect(screen.queryByText(/\[!\]/)).not.toBeInTheDocument()
	})

	it('renders the error status and message', () => {
		const store = new RootStore()
		store.errorStore.setError('Something went wrong')

		renderWithStore(<Error/>, store)

		expect(screen.getByText('[!] ERROR')).toBeInTheDocument()
		expect(screen.getByText('Something went wrong')).toBeInTheDocument()
	})

	it('closes a single error', async () => {
		const user = userEvent.setup()
		const store = new RootStore()
		store.errorStore.setError('Something went wrong')

		renderWithStore(<Error/>, store)
		await user.click(screen.getByRole('button', {name: 'Close'}))

		expect(screen.queryByText('Something went wrong')).not.toBeInTheDocument()
	})

	it('closes all errors', async () => {
		const user = userEvent.setup()
		const store = new RootStore()
		store.errorStore.setError('first')
		store.errorStore.setError('second')

		renderWithStore(<Error/>, store)
		await user.click(screen.getByRole('button', {name: /close all \(2\)/i}))

		expect(screen.queryByText('first')).not.toBeInTheDocument()
		expect(screen.queryByText('second')).not.toBeInTheDocument()
	})
})
