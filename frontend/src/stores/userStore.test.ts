import {beforeEach, describe, expect, it, vi} from 'vitest'

vi.mock('@/requests/UsersRequests.ts', () => ({
	getCurrentUser: vi.fn(),
	getAllUsers: vi.fn(),
	getUserById: vi.fn(),
	updateUser: vi.fn(),
	deleteUser: vi.fn(),
}))

vi.mock('@/requests/MainRequest.ts', () => ({
	request: vi.fn(),
	setToken: vi.fn(),
	getToken: vi.fn(),
	deleteToken: vi.fn(),
}))

import * as usersRequests from '@/requests/UsersRequests.ts'
import {RootStore} from '@/stores/rootStore.ts'
import {makeUser} from '@/test/fixtures.ts'

describe('UserStore', () => {
	let store: RootStore

	beforeEach(() => {
		store = new RootStore()
	})

	it('loads the current user', async () => {
		const user = makeUser()
		vi.mocked(usersRequests.getCurrentUser).mockResolvedValue(user)

		await store.userStore.getCurrentUser()

		expect(store.userStore.currentUser).toEqual(user)
	})

	it('keeps the current user undefined when the server returns null', async () => {
		vi.mocked(usersRequests.getCurrentUser).mockResolvedValue(null)

		await store.userStore.getCurrentUser()

		expect(store.userStore.currentUser).toBeUndefined()
	})

	it('updates the current user and reloads it', async () => {
		const user = makeUser({firstName: 'Jane'})
		vi.mocked(usersRequests.updateUser).mockResolvedValue(user)
		const getCurrentUser = vi.spyOn(store.userStore, 'getCurrentUser').mockResolvedValue(undefined)

		await store.userStore.updateCurrentUser(user)

		expect(usersRequests.updateUser).toHaveBeenCalledWith(user)
		expect(getCurrentUser).toHaveBeenCalledTimes(1)
	})

	it('stores request errors', async () => {
		vi.mocked(usersRequests.getCurrentUser).mockRejectedValue(Object.assign(new Error('Server error'), {code: '500'}))

		await expect(store.userStore.getCurrentUser()).rejects.toThrow('Server error')

		expect(store.errorStore.errors?.[0]).toMatchObject({
			message: 'Server error',
			code: '500',
		})
	})
})
