import {screen} from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import {describe, expect, it, vi} from 'vitest'
import {ButtonRefresh} from '@/components/ButtonRefresh'
import {renderWithStore} from '@/test/renderWithStore.tsx'

describe('ButtonRefresh', () => {
	it('calls onClick when pressed', async () => {
		const user = userEvent.setup()
		const onClick = vi.fn()

		renderWithStore(
			<ButtonRefresh aria-label="Refresh" onClick={onClick} isLoading={false}/>,
		)

		await user.click(screen.getByRole('button', {name: 'Refresh'}))

		expect(onClick).toHaveBeenCalledTimes(1)
	})

	it('is disabled while loading', () => {
		renderWithStore(
			<ButtonRefresh aria-label="Refresh" onClick={vi.fn()} isLoading/>,
		)

		expect(screen.getByRole('button', {name: 'Refresh'})).toBeDisabled()
	})
})
