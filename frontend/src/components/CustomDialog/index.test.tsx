import {useDialog} from '@chakra-ui/react'
import {screen, waitFor} from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import {describe, expect, it, vi} from 'vitest'
import CustomDialog from '@/components/CustomDialog'
import {renderWithStore} from '@/test/renderWithStore.tsx'

const Harness = ({
	onSave,
	noFooter,
}: {
	onSave: () => Promise<void>
	noFooter?: boolean
}) => {
	const dialog = useDialog()

	return (
		<>
			<output data-testid="open-state">{String(dialog.open)}</output>
			<button onClick={() => dialog.setOpen(true)}>open</button>
			<CustomDialog
				title="Test dialog"
				useDialogReturn={dialog}
				noFooter={noFooter}
				saveButtonParms={{onClick: onSave, text: 'Save'}}
			>
				Dialog body
			</CustomDialog>
		</>
	)
}

describe('CustomDialog', () => {
	it('opens, calls the save handler and closes', async () => {
		const user = userEvent.setup()
		const onSave = vi.fn().mockResolvedValue(undefined)

		renderWithStore(<Harness onSave={onSave}/>)

		await user.click(screen.getByRole('button', {name: 'open'}))
		expect(await screen.findByText('Test dialog')).toBeInTheDocument()
		expect(screen.getByText('Dialog body')).toBeInTheDocument()

		await user.click(screen.getByRole('button', {name: 'Save'}))

		expect(onSave).toHaveBeenCalledTimes(1)
		await waitFor(() => {
			expect(screen.getByTestId('open-state')).toHaveTextContent('false')
		})
	})

	it('disables the save button while the handler is running', async () => {
		const user = userEvent.setup()
		let resolveSave!: () => void
		const onSave = vi.fn(() => new Promise<void>(resolve => {
			resolveSave = resolve
		}))

		renderWithStore(<Harness onSave={onSave}/>)

		await user.click(screen.getByRole('button', {name: 'open'}))
		const saveButton = await screen.findByRole('button', {name: 'Save'})
		await user.click(saveButton)

		expect(saveButton).toBeDisabled()

		resolveSave()
		await waitFor(() => {
			expect(screen.getByTestId('open-state')).toHaveTextContent('false')
		})
	})

	it('renders the custom footer buttons when provided', async () => {
		const user = userEvent.setup()

		const CustomFooterHarness = () => {
			const dialog = useDialog()
			return (
				<>
					<button onClick={() => dialog.setOpen(true)}>open</button>
					<CustomDialog
						title="Custom footer"
						useDialogReturn={dialog}
						onCancelButton={<button>Custom cancel</button>}
						onSaveButton={<button>Custom save</button>}
					>
						body
					</CustomDialog>
				</>
			)
		}

		renderWithStore(<CustomFooterHarness/>)

		await user.click(screen.getByRole('button', {name: 'open'}))

		expect(await screen.findByRole('button', {name: 'Custom cancel'})).toBeInTheDocument()
		expect(screen.getByRole('button', {name: 'Custom save'})).toBeInTheDocument()
	})

	it('does not render the footer when noFooter is set', async () => {
		const user = userEvent.setup()

		renderWithStore(<Harness onSave={vi.fn().mockResolvedValue(undefined)} noFooter/>)

		await user.click(screen.getByRole('button', {name: 'open'}))

		expect(await screen.findByText('Test dialog')).toBeInTheDocument()
		expect(screen.queryByRole('button', {name: 'Save'})).not.toBeInTheDocument()
		expect(screen.queryByRole('button', {name: 'Cancel'})).not.toBeInTheDocument()
	})
})
