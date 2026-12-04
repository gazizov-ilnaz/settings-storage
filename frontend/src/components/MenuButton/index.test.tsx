import {screen} from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import {describe, expect, it, vi} from 'vitest'
import MenuButton from '@/components/MenuButton'
import {renderWithStore} from '@/test/renderWithStore.tsx'

describe('MenuButton', () => {
	it('renders nothing visible when isVisible is false', () => {
		renderWithStore(
			<MenuButton item={{id: 1}} isVisible={false} editItem={vi.fn()} deleteItem={vi.fn()}/>,
		)

		expect(screen.queryByRole('button', {name: 'Actions'})).not.toBeInTheDocument()
	})

	it('calls editItem for the clicked item', async () => {
		const user = userEvent.setup()
		const item = {id: 1, name: 'App 1'}
		const editItem = vi.fn()

		renderWithStore(
			<MenuButton item={item} isVisible editItem={editItem}/>,
		)

		await user.click(screen.getByRole('button', {name: 'Actions'}))
		await user.click(await screen.findByText('Edit'))

		expect(editItem).toHaveBeenCalledWith(item)
	})

	it('calls deleteItem for the clicked item', async () => {
		const user = userEvent.setup()
		const item = {id: 1, name: 'App 1'}
		const deleteItem = vi.fn()

		renderWithStore(
			<MenuButton item={item} isVisible deleteItem={deleteItem}/>,
		)

		await user.click(screen.getByRole('button', {name: 'Actions'}))
		await user.click(await screen.findByText('Delete'))

		expect(deleteItem).toHaveBeenCalledWith(item)
	})

	it('does not render the edit action when no handler is passed', async () => {
		const user = userEvent.setup()

		renderWithStore(
			<MenuButton item={{id: 1}} isVisible deleteItem={vi.fn()}/>,
		)

		await user.click(screen.getByRole('button', {name: 'Actions'}))

		expect(await screen.findByText('Delete')).toBeInTheDocument()
		expect(screen.queryByText('Edit')).not.toBeInTheDocument()
	})
})
