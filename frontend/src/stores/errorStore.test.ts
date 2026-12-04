import {describe, expect, it} from 'vitest'
import {ErrorStore} from '@/stores/errorStore.ts'

describe('ErrorStore', () => {
	it('adds an error with default status and generated id', () => {
		const store = new ErrorStore()

		store.setError('Something went wrong')

		expect(store.errors).toHaveLength(1)
		expect(store.errors?.[0]).toMatchObject({
			message: 'Something went wrong',
			status: 'error',
		})
		expect(store.errors?.[0].id).toBeTruthy()
	})

	it('adds an error with a custom status and code', () => {
		const store = new ErrorStore()

		store.setError('Conflict', '409', 'warning')

		expect(store.errors?.[0]).toMatchObject({
			message: 'Conflict',
			status: 'warning',
			code: '409',
		})
	})

	it('keeps several errors in insertion order', () => {
		const store = new ErrorStore()

		store.setError('first')
		store.setError('second')

		expect(store.errors?.map(error => error.message)).toEqual(['first', 'second'])
	})

	it('removes an error by id', () => {
		const store = new ErrorStore()
		store.setError('first')
		store.setError('second')
		const firstId = store.errors![0].id

		store.clearError(firstId)

		expect(store.errors).toHaveLength(1)
		expect(store.errors?.[0].message).toBe('second')
	})

	it('clears all errors', () => {
		const store = new ErrorStore()
		store.setError('first')
		store.setError('second')

		store.clearAll()

		expect(store.errors).toBeUndefined()
	})
})
