import {beforeEach, describe, expect, it, vi} from 'vitest'

vi.mock('@/requests/MainRequest.ts', () => ({
	request: vi.fn(),
}))

import {request} from '@/requests/MainRequest.ts'
import {RequestMethod} from '@/types/enums/RequestMethod.ts'
import {
	createSetting,
	deleteSetting,
	getAllSettings,
	getSetting,
	updateSetting,
} from '@/requests/SettingsRequests.ts'

describe('SettingsRequests', () => {
	beforeEach(() => {
		vi.mocked(request).mockReset()
	})

	it('loads settings for an application', async () => {
		vi.mocked(request).mockResolvedValue([])

		await getAllSettings(7)

		expect(request).toHaveBeenCalledWith('api/settings/all/7', RequestMethod.GET)
	})

	it('loads one setting by id', async () => {
		vi.mocked(request).mockResolvedValue({id: 3, name: 'theme', value: 'dark'})

		await getSetting(3)

		expect(request).toHaveBeenCalledWith('api/settings/3', RequestMethod.GET)
	})

	it('creates a setting with the application id', async () => {
		vi.mocked(request).mockResolvedValue(undefined)

		await createSetting(7, 'theme', 'dark')

		expect(request).toHaveBeenCalledWith('api/settings', RequestMethod.POST, {
			applicationId: 7,
			name: 'theme',
			value: 'dark',
		})
	})

	it('updates a setting using only id, name and value', async () => {
		vi.mocked(request).mockResolvedValue(undefined)

		await updateSetting({id: 3, name: 'theme', value: 'light'})

		expect(request).toHaveBeenCalledWith('api/settings', RequestMethod.PUT, {
			id: 3,
			name: 'theme',
			value: 'light',
		})
	})

	it('deletes a setting by id', async () => {
		vi.mocked(request).mockResolvedValue(undefined)

		await deleteSetting(3)

		expect(request).toHaveBeenCalledWith('api/settings/3', RequestMethod.DELETE)
	})
})
