import {screen} from '@testing-library/react'
import {describe, expect, it} from 'vitest'
import AdministrationPage from '@/pages/AdministrationPage'
import {RootStore} from '@/stores/rootStore.ts'
import {renderWithStore} from '@/test/renderWithStore.tsx'

describe('AdministrationPage', () => {
	it('renders the users table', () => {
		renderWithStore(<AdministrationPage/>, new RootStore())

		expect(screen.getByText('No users found.')).toBeInTheDocument()
	})
})
