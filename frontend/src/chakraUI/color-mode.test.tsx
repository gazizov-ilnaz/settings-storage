import {screen, waitFor} from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import {afterEach, describe, expect, it} from 'vitest'
import {ColorModeButton, DarkMode, LightMode} from '@/chakraUI/color-mode.tsx'
import {renderWithStore} from '@/test/renderWithStore.tsx'

describe('color mode', () => {
	afterEach(() => {
		document.documentElement.classList.remove('dark')
	})

	it('renders light and dark wrappers with their theme classes', () => {
		renderWithStore(
			<>
				<LightMode>light content</LightMode>
				<DarkMode>dark content</DarkMode>
			</>,
		)

		expect(screen.getByText('light content')).toHaveClass('chakra-theme', 'light')
		expect(screen.getByText('dark content')).toHaveClass('chakra-theme', 'dark')
	})

	it('toggles the document theme when the color mode button is clicked', async () => {
		const user = userEvent.setup()

		renderWithStore(<ColorModeButton/>)

		const button = await screen.findByRole('button', {name: 'Toggle color mode'})
		expect(document.documentElement).not.toHaveClass('dark')

		await user.click(button)
		await waitFor(() => expect(document.documentElement).toHaveClass('dark'))

		await user.click(button)
		await waitFor(() => expect(document.documentElement).not.toHaveClass('dark'))
	})
})
