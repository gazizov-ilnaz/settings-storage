import {beforeEach, describe, expect, it, vi} from 'vitest'

vi.mock('@/requests/SettingsRequests.ts', () => ({
	getAllSettings: vi.fn(),
	getSetting: vi.fn(),
	createSetting: vi.fn(),
	updateSetting: vi.fn(),
	deleteSetting: vi.fn(),
}))

vi.mock('@/requests/MainRequest.ts', () => ({
	request: vi.fn(),
	setToken: vi.fn(),
	getToken: vi.fn(),
	deleteToken: vi.fn(),
}))

import * as settingsRequests from '@/requests/SettingsRequests.ts'
import {RootStore} from '@/stores/rootStore.ts'
import {makeApplication, makeSetting} from '@/test/fixtures.ts'

describe('SettingsStore', () => {
	let store: RootStore

	beforeEach(() => {
		store = new RootStore()
	})

	it('does not load settings without a selected application', async () => {
		await store.settingsStore.getAllSettings()

		expect(settingsRequests.getAllSettings).not.toHaveBeenCalled()
	})

	it('loads settings for the selected application', async () => {
		const application = makeApplication()
		const settings = [makeSetting(), makeSetting({id: 2, name: 'locale', value: 'en'})]
		store.applicationsStore.selectApplication(application)
		vi.mocked(settingsRequests.getAllSettings).mockResolvedValue(settings)

		await store.settingsStore.getAllSettings()

		expect(settingsRequests.getAllSettings).toHaveBeenCalledWith(application.id)
		expect(store.settingsStore.settings).toEqual(settings)
	})

	it('clears settings when the server returns an empty list', async () => {
		store.applicationsStore.selectApplication(makeApplication())
		store.settingsStore.settings = [makeSetting()]
		vi.mocked(settingsRequests.getAllSettings).mockResolvedValue([])

		await store.settingsStore.getAllSettings()

		expect(store.settingsStore.settings).toBeUndefined()
	})

	it('does not create a setting without a selected application or setting', async () => {
		await store.settingsStore.createSetting()

		store.applicationsStore.selectApplication(makeApplication())
		await store.settingsStore.createSetting()

		expect(settingsRequests.createSetting).not.toHaveBeenCalled()
	})

	it('creates a setting and reloads the list', async () => {
		const application = makeApplication()
		const setting = makeSetting()
		store.applicationsStore.selectApplication(application)
		store.settingsStore.selectSetting(setting)
		vi.mocked(settingsRequests.createSetting).mockResolvedValue(undefined)
		vi.mocked(settingsRequests.getAllSettings).mockResolvedValue([setting])

		await store.settingsStore.createSetting()

		expect(settingsRequests.createSetting).toHaveBeenCalledWith(application.id, setting.name, setting.value)
		expect(store.settingsStore.settings).toEqual([setting])
		expect(store.settingsStore.selectedSetting).toBeUndefined()
	})

	it('updates the selected setting', async () => {
		const setting = makeSetting({value: 'light'})
		store.applicationsStore.selectApplication(makeApplication())
		store.settingsStore.selectSetting(setting)
		vi.mocked(settingsRequests.updateSetting).mockResolvedValue(undefined)
		vi.mocked(settingsRequests.getAllSettings).mockResolvedValue([setting])

		await store.settingsStore.updateSetting()

		expect(settingsRequests.updateSetting).toHaveBeenCalledWith(setting)
		expect(store.settingsStore.selectedSetting).toBeUndefined()
	})

	it('deletes the selected setting', async () => {
		const setting = makeSetting()
		store.applicationsStore.selectApplication(makeApplication())
		store.settingsStore.selectSetting(setting)
		vi.mocked(settingsRequests.deleteSetting).mockResolvedValue(undefined)
		vi.mocked(settingsRequests.getAllSettings).mockResolvedValue([])

		await store.settingsStore.deleteSetting()

		expect(settingsRequests.deleteSetting).toHaveBeenCalledWith(setting.id)
		expect(store.settingsStore.selectedSetting).toBeUndefined()
	})

	it('stores the error when loading settings fails', async () => {
		store.applicationsStore.selectApplication(makeApplication())
		vi.mocked(settingsRequests.getAllSettings).mockRejectedValue(
			Object.assign(new Error('Server error'), {code: '500'}),
		)

		await expect(store.settingsStore.getAllSettings()).rejects.toThrow('Server error')

		expect(store.errorStore.errors?.[0]).toMatchObject({message: 'Server error', code: '500'})
	})
})
