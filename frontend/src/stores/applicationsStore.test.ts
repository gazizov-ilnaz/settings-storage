import {beforeEach, describe, expect, it, vi} from 'vitest'

vi.mock('@/requests/ApplicationsRequests.ts', () => ({
	getAllApplications: vi.fn(),
	getApplication: vi.fn(),
	saveApplication: vi.fn(),
	updateApplication: vi.fn(),
	deleteApplication: vi.fn(),
}))

vi.mock('@/requests/MainRequest.ts', () => ({
	request: vi.fn(),
	setToken: vi.fn(),
	getToken: vi.fn(),
	deleteToken: vi.fn(),
}))

import * as applicationsRequests from '@/requests/ApplicationsRequests.ts'
import {RootStore} from '@/stores/rootStore.ts'
import {makeApplication} from '@/test/fixtures.ts'

describe('ApplicationsStore', () => {
	let store: RootStore

	beforeEach(() => {
		store = new RootStore()
	})

	it('loads all applications', async () => {
		const applications = [makeApplication(), makeApplication({id: 2, name: 'App 2'})]
		vi.mocked(applicationsRequests.getAllApplications).mockResolvedValue(applications)

		await store.applicationsStore.getAllApplications()

		expect(store.applicationsStore.applications).toEqual(applications)
	})

	it('does not save an application with an empty name', async () => {
		store.applicationsStore.setNewApplicationName('')

		await store.applicationsStore.saveApplication()

		expect(applicationsRequests.saveApplication).not.toHaveBeenCalled()
	})

	it('saves an application and reloads the list', async () => {
		const saved = [makeApplication({name: 'New app'})]
		store.applicationsStore.setNewApplicationName('New app')
		store.applicationsStore.selectApplication(makeApplication())
		vi.mocked(applicationsRequests.saveApplication).mockResolvedValue(undefined)
		vi.mocked(applicationsRequests.getAllApplications).mockResolvedValue(saved)

		await store.applicationsStore.saveApplication()

		expect(applicationsRequests.saveApplication).toHaveBeenCalledWith('New app')
		expect(store.applicationsStore.applications).toEqual(saved)
		expect(store.applicationsStore.newApplicationName).toBe('')
		expect(store.applicationsStore.selectedApplication).toBeUndefined()
	})

	it('does not update without a selected application', async () => {
		store.applicationsStore.setNewApplicationName('Renamed')

		await store.applicationsStore.updateApplication()

		expect(applicationsRequests.updateApplication).not.toHaveBeenCalled()
	})

	it('updates the selected application', async () => {
		const application = makeApplication()
		store.applicationsStore.selectApplication(application)
		store.applicationsStore.setNewApplicationName('Renamed')
		vi.mocked(applicationsRequests.updateApplication).mockResolvedValue(undefined)
		vi.mocked(applicationsRequests.getAllApplications).mockResolvedValue([makeApplication({name: 'Renamed'})])

		await store.applicationsStore.updateApplication()

		expect(applicationsRequests.updateApplication).toHaveBeenCalledWith({id: application.id, name: 'Renamed'})
		expect(store.applicationsStore.newApplicationName).toBe('')
		expect(store.applicationsStore.selectedApplication).toBeUndefined()
	})

	it('does not delete without a selected application', async () => {
		await store.applicationsStore.deleteApplication()

		expect(applicationsRequests.deleteApplication).not.toHaveBeenCalled()
	})

	it('deletes the selected application and reloads the list', async () => {
		const application = makeApplication()
		store.applicationsStore.selectApplication(application)
		vi.mocked(applicationsRequests.deleteApplication).mockResolvedValue(undefined)
		vi.mocked(applicationsRequests.getAllApplications).mockResolvedValue([])

		await store.applicationsStore.deleteApplication()

		expect(applicationsRequests.deleteApplication).toHaveBeenCalledWith(application.id)
		expect(store.applicationsStore.selectedApplication).toBeUndefined()
		expect(store.applicationsStore.applications).toEqual([])
	})

	it('keeps the entered name and stores the error when saving fails', async () => {
		store.applicationsStore.setNewApplicationName('New app')
		vi.mocked(applicationsRequests.saveApplication).mockRejectedValue(
			Object.assign(new Error('Server error'), {code: '500'}),
		)

		await expect(store.applicationsStore.saveApplication()).rejects.toThrow('Server error')

		expect(store.applicationsStore.newApplicationName).toBe('New app')
		expect(store.errorStore.errors?.[0]).toMatchObject({message: 'Server error', code: '500'})
	})
})
