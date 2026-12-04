import {beforeEach, describe, expect, it, vi} from 'vitest'

vi.mock('@/requests/AccountsRequests.ts', () => ({
	login: vi.fn(),
	register: vi.fn(),
	updateAccount: vi.fn(),
	deleteAccount: vi.fn(),
}))

vi.mock('@/requests/MainRequest.ts', () => ({
	request: vi.fn(),
	setToken: vi.fn(),
	getToken: vi.fn(),
	deleteToken: vi.fn(),
}))

import * as accountsRequests from '@/requests/AccountsRequests.ts'
import {deleteToken} from '@/requests/MainRequest.ts'
import {RootStore} from '@/stores/rootStore.ts'

describe('AccountStore', () => {
	let store: RootStore

	beforeEach(() => {
		store = new RootStore()
	})

	it('logs in and refreshes the current user', async () => {
		vi.mocked(accountsRequests.login).mockResolvedValue({token: 'jwt'})
		const getCurrentUser = vi.spyOn(store.userStore, 'getCurrentUser').mockResolvedValue(undefined)

		await store.accountStore.loginUser('john', 'secret')

		expect(accountsRequests.login).toHaveBeenCalledWith('john', 'secret')
		expect(getCurrentUser).toHaveBeenCalledTimes(1)
	})

	it('registers and refreshes the current user', async () => {
		vi.mocked(accountsRequests.register).mockResolvedValue({token: 'jwt'})
		const getCurrentUser = vi.spyOn(store.userStore, 'getCurrentUser').mockResolvedValue(undefined)

		await store.accountStore.registerUser('john@example.com', 'john', 'secret')

		expect(accountsRequests.register).toHaveBeenCalledWith('john@example.com', 'john', 'secret')
		expect(getCurrentUser).toHaveBeenCalledTimes(1)
	})

	it('clears the token and all user data on logout', async () => {
		store.userStore.currentUser = {id: 1, login: 'john', email: 'j@e.c', role: 'USER', firstName: 'J', lastName: 'D'}
		store.applicationsStore.applications = [{id: 1, name: 'App'}]
		store.applicationsStore.selectedApplication = {id: 1, name: 'App'}
		store.settingsStore.settings = [{id: 1, name: 'theme', value: 'dark'}]
		store.administrationStore.users = []
		store.errorStore.setError('boom')

		await store.accountStore.logoutUser()

		expect(deleteToken).toHaveBeenCalledTimes(1)
		expect(store.userStore.currentUser).toBeUndefined()
		expect(store.applicationsStore.applications).toBeUndefined()
		expect(store.applicationsStore.selectedApplication).toBeUndefined()
		expect(store.settingsStore.settings).toBeUndefined()
		expect(store.administrationStore.users).toBeUndefined()
		expect(store.errorStore.errors).toBeUndefined()
	})

	it('keeps the error in the store when login fails', async () => {
		vi.mocked(accountsRequests.login).mockRejectedValue(Object.assign(new Error('Invalid login or password'), {code: '401'}))

		await expect(store.accountStore.loginUser('john', 'wrong')).rejects.toThrow('Invalid login or password')

		expect(store.errorStore.errors?.[0]).toMatchObject({
			message: 'Invalid login or password',
			code: '401',
		})
	})
})
