import {describe, expect, it} from 'vitest'
import {Fetcher} from '@/stores/fetcher.ts'
import {RootStore} from '@/stores/rootStore.ts'

describe('Fetcher', () => {
	it('toggles isLoading while the request is in flight', async () => {
		const rootStore = new RootStore()
		const fetcher = new Fetcher(rootStore)
		let resolveRequest!: () => void
		const request = new Promise<string>(resolve => {
			resolveRequest = () => resolve('result')
		})

		const promise = fetcher.executeAsync(() => request)

		expect(fetcher.isLoading).toBe(true)

		resolveRequest()

		await expect(promise).resolves.toBe('result')
		expect(fetcher.isLoading).toBe(false)
	})

	it('stores the error in the error store and rethrows it', async () => {
		const rootStore = new RootStore()
		const fetcher = new Fetcher(rootStore)
		const error = Object.assign(new Error('Conflict'), {code: '409'})

		await expect(fetcher.executeAsync(async () => {
			throw error
		})).rejects.toBe(error)

		expect(fetcher.isLoading).toBe(false)
		expect(rootStore.errorStore.errors).toHaveLength(1)
		expect(rootStore.errorStore.errors?.[0]).toMatchObject({
			message: 'Conflict',
			code: '409',
			status: 'error',
		})
	})
})
