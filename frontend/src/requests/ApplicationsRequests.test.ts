import {beforeEach, describe, expect, it, vi} from 'vitest'

vi.mock('@/requests/MainRequest.ts', () => ({
	request: vi.fn(),
}))

import {request} from '@/requests/MainRequest.ts'
import {RequestMethod} from '@/types/enums/RequestMethod.ts'
import {
	deleteApplication,
	getAllApplications,
	getApplication,
	saveApplication,
	updateApplication,
} from '@/requests/ApplicationsRequests.ts'

describe('ApplicationsRequests', () => {
	beforeEach(() => {
		vi.mocked(request).mockReset()
	})

	it('loads all applications', async () => {
		vi.mocked(request).mockResolvedValue([])

		await getAllApplications()

		expect(request).toHaveBeenCalledWith('api/applications', RequestMethod.GET)
	})

	it('loads one application by id', async () => {
		vi.mocked(request).mockResolvedValue({id: 5, name: 'App'})

		await getApplication(5)

		expect(request).toHaveBeenCalledWith('api/applications/5', RequestMethod.GET)
	})

	it('saves a new application', async () => {
		vi.mocked(request).mockResolvedValue(undefined)

		await saveApplication('New app')

		expect(request).toHaveBeenCalledWith('api/applications', RequestMethod.POST, {name: 'New app'})
	})

	it('updates an application', async () => {
		const application = {id: 5, name: 'Renamed'}
		vi.mocked(request).mockResolvedValue(undefined)

		await updateApplication(application)

		expect(request).toHaveBeenCalledWith('api/applications', RequestMethod.PUT, application)
	})

	it('deletes an application by id', async () => {
		vi.mocked(request).mockResolvedValue(undefined)

		await deleteApplication(5)

		expect(request).toHaveBeenCalledWith('api/applications/5', RequestMethod.DELETE)
	})
})
