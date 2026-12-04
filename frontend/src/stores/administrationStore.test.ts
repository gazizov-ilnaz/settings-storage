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

describe('AdministrationStore', () => {
	let store: RootStore

	beforeEach(() => {
		store = new RootStore()
	})

	it('selects a user', () => {
		const user = makeUser()

		store.administrationStore.selectUser(user)

		expect(store.administrationStore.selectedUser).toEqual(user)
	})

	it('loads all users', async () => {
		const users = [makeUser(), makeUser({id: 2, login: 'jane'})]
		vi.mocked(usersRequests.getAllUsers).mockResolvedValue(users)

		await store.administrationStore.getAllUsers()

		expect(store.administrationStore.users).toEqual(users)
	})

	it('does not delete without a selected user', async () => {
		await store.administrationStore.deleteUser()

		expect(usersRequests.deleteUser).not.toHaveBeenCalled()
	})

	it('deletes the selected user and reloads the list', async () => {
		const user = makeUser()
		store.administrationStore.selectUser(user)
		vi.mocked(usersRequests.deleteUser).mockResolvedValue(undefined)
		vi.mocked(usersRequests.getAllUsers).mockResolvedValue([])

		await store.administrationStore.deleteUser()

		expect(usersRequests.deleteUser).toHaveBeenCalledWith(user.id)
		expect(store.administrationStore.selectedUser).toBeUndefined()
		expect(store.administrationStore.users).toEqual([])
	})

	it('stores the error when deleting fails', async () => {
		store.administrationStore.selectUser(makeUser())
		vi.mocked(usersRequests.deleteUser).mockRejectedValue(
			Object.assign(new Error('Forbidden'), {code: '403'}),
		)

		await expect(store.administrationStore.deleteUser()).rejects.toThrow('Forbidden')

		expect(store.errorStore.errors?.[0]).toMatchObject({message: 'Forbidden', code: '403'})
	})
})
