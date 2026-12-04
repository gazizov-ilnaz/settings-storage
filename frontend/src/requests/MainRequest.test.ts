import {afterEach, beforeEach, describe, expect, it, vi} from 'vitest'

const loadMainRequest = async () => {
	vi.resetModules()
	return import('@/requests/MainRequest.ts')
}

describe('MainRequest', () => {
	const fetchMock = vi.fn()

	beforeEach(() => {
		vi.stubGlobal('fetch', fetchMock)
	})

	afterEach(() => {
		vi.unstubAllGlobals()
		vi.unstubAllEnvs()
		localStorage.clear()
	})

	it('stores, reads and deletes the token in localStorage', async () => {
		const {setToken, getToken, deleteToken} = await loadMainRequest()

		setToken({token: 'abc123'})

		expect(localStorage.getItem('Bearer')).toBe('abc123')
		expect(getToken()).toBe('abc123')

		deleteToken()

		expect(localStorage.getItem('Bearer')).toBeNull()
		expect(getToken()).toBeNull()
	})

	it('sends a GET request with the bearer token and parses JSON', async () => {
		const payload = [{id: 1, name: 'App 1'}]
		fetchMock.mockResolvedValue(new Response(JSON.stringify(payload), {
			status: 200,
			headers: {'Content-Type': 'application/json'},
		}))

		const {request, setToken} = await loadMainRequest()
		setToken({token: 'abc123'})

		const result = await request('/api/applications', 'GET')

		expect(fetchMock).toHaveBeenCalledTimes(1)
		expect(fetchMock).toHaveBeenCalledWith('/api/applications', expect.objectContaining({
			method: 'GET',
			mode: 'cors',
			cache: 'no-cache',
			credentials: 'omit',
			referrerPolicy: 'no-referrer',
			headers: {Authorization: 'Bearer abc123'},
			body: null,
		}))
		expect(result).toEqual(payload)
	})

	it('serializes the body and sets Content-Type for requests with data', async () => {
		fetchMock.mockResolvedValue(new Response(JSON.stringify({id: 1}), {status: 200}))

		const {request} = await loadMainRequest()

		await request('/api/applications', 'POST', {name: 'New app'})

		expect(fetchMock).toHaveBeenCalledWith('/api/applications', expect.objectContaining({
			method: 'POST',
			headers: expect.objectContaining({
				'Content-Type': 'application/json',
			}),
			body: JSON.stringify({name: 'New app'}),
		}))
	})

	it('returns null for an empty response body', async () => {
		fetchMock.mockResolvedValue(new Response(null, {status: 204}))

		const {request} = await loadMainRequest()

		await expect(request('/api/settings', 'DELETE')).resolves.toBeNull()
	})

	it('deletes the token on 401 and rejects with the server error', async () => {
		fetchMock.mockResolvedValue(new Response(JSON.stringify({status: 401, message: 'Unauthorized'}), {
			status: 401,
			headers: {'Content-Type': 'application/json'},
		}))

		const {request, setToken, getToken} = await loadMainRequest()
		setToken({token: 'expired'})

		await expect(request('/api/applications', 'GET')).rejects.toMatchObject({
			message: 'Status: 401 Unauthorized',
			code: '401',
		})
		expect(getToken()).toBeNull()
	})

	it('returns null for a failed /me request and clears the token', async () => {
		fetchMock.mockResolvedValue(new Response(JSON.stringify({status: 401, message: 'Unauthorized'}), {
			status: 401,
			headers: {'Content-Type': 'application/json'},
		}))

		const {request, setToken, getToken} = await loadMainRequest()
		setToken({token: 'expired'})

		await expect(request('/api/users/me', 'GET')).resolves.toBeNull()
		expect(getToken()).toBeNull()
	})

	it('builds the error message from the response body when it is not JSON', async () => {
		fetchMock.mockResolvedValue(new Response('', {
			status: 500,
			statusText: 'Internal Server Error',
		}))

		const {request} = await loadMainRequest()

		await expect(request('/api/applications', 'GET')).rejects.toMatchObject({
			code: '500',
		})
	})

	it('prefixes the url with VITE_API_URL when it is configured', async () => {
		vi.stubEnv('VITE_API_URL', 'http://api.test')
		fetchMock.mockResolvedValue(new Response(JSON.stringify([]), {status: 200}))

		const {request} = await loadMainRequest()

		await request('api/users', 'GET')

		expect(fetchMock).toHaveBeenCalledWith('http://api.test/api/users', expect.any(Object))
	})

	it('propagates network errors', async () => {
		fetchMock.mockRejectedValue(new Error('network down'))

		const {request} = await loadMainRequest()

		await expect(request('/api/users', 'GET')).rejects.toThrow('network down')
	})
})
