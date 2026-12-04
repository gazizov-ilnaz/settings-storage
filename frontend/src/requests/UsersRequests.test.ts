import {beforeEach, describe, expect, it, vi} from 'vitest'

vi.mock('@/requests/MainRequest.ts', () => ({
	request: vi.fn(),
}))

import {request} from '@/requests/MainRequest.ts'
import {RequestMethod} from '@/types/enums/RequestMethod.ts'
import {
	deleteUser,
	getAllUsers,
	getCurrentUser,
	getUserById,
	updateUser,
} from '@/requests/UsersRequests.ts'

describe('UsersRequests', () => {
	beforeEach(() => {
		vi.mocked(request).mockReset()
	})

	it('loads the current user', async () => {
		vi.mocked(request).mockResolvedValue(null)

		await getCurrentUser()

		expect(request).toHaveBeenCalledWith('api/users/me', RequestMethod.GET)
	})

	it('loads all users', async () => {
		vi.mocked(request).mockResolvedValue([])

		await getAllUsers()

		expect(request).toHaveBeenCalledWith('api/users', RequestMethod.GET)
	})

	it('loads a user by id', async () => {
		vi.mocked(request).mockResolvedValue({id: 2})

		await getUserById(2)

		expect(request).toHaveBeenCalledWith('api/users/2', RequestMethod.GET)
	})

	it('updates a user', async () => {
		const user = {
			id: 2,
			login: 'john',
			email: 'john@example.com',
			role: 'USER' as const,
			firstName: 'John',
			lastName: 'Doe',
		}
		vi.mocked(request).mockResolvedValue(user)

		await updateUser(user)

		expect(request).toHaveBeenCalledWith('api/users', RequestMethod.PUT, user)
	})

	it('deletes a user by id', async () => {
		vi.mocked(request).mockResolvedValue(undefined)

		await deleteUser(2)

		expect(request).toHaveBeenCalledWith('api/users/2', RequestMethod.DELETE)
	})
})
