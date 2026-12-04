import {beforeEach, describe, expect, it, vi} from 'vitest'

vi.mock('@/requests/MainRequest.ts', () => ({
	request: vi.fn(),
	setToken: vi.fn(),
}))

import {request, setToken} from '@/requests/MainRequest.ts'
import {RequestMethod} from '@/types/enums/RequestMethod.ts'
import {deleteAccount, login, register, updateAccount} from '@/requests/AccountsRequests.ts'

describe('AccountsRequests', () => {
	beforeEach(() => {
		vi.mocked(request).mockReset()
		vi.mocked(setToken).mockReset()
	})

	it('logs in and stores the returned token', async () => {
		const token = {token: 'jwt-token'}
		vi.mocked(request).mockResolvedValue(token)

		const result = await login('john', 'secret')

		expect(request).toHaveBeenCalledWith('api/accounts/login', RequestMethod.POST, {
			login: 'john',
			password: 'secret',
		})
		expect(setToken).toHaveBeenCalledWith(token)
		expect(result).toEqual(token)
	})

	it('registers and stores the returned token', async () => {
		const token = {token: 'jwt-token'}
		vi.mocked(request).mockResolvedValue(token)

		const result = await register('john@example.com', 'john', 'secret')

		expect(request).toHaveBeenCalledWith('api/accounts/register', RequestMethod.POST, {
			email: 'john@example.com',
			login: 'john',
			password: 'secret',
		})
		expect(setToken).toHaveBeenCalledWith(token)
		expect(result).toEqual(token)
	})

	it('sends the account update', async () => {
		const account = {id: 1, email: 'a@b.c', login: 'john', password: 'secret', role: 'USER' as const}
		vi.mocked(request).mockResolvedValue(account)

		await updateAccount(account)

		expect(request).toHaveBeenCalledWith('api/accounts', RequestMethod.PUT, account)
	})

	it('sends the account deletion', async () => {
		vi.mocked(request).mockResolvedValue(undefined)

		await deleteAccount()

		expect(request).toHaveBeenCalledWith('api/accounts', RequestMethod.DELETE)
	})
})
