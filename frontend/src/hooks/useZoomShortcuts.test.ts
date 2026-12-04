import {renderHook} from '@testing-library/react'
import {afterEach, describe, expect, it, vi} from 'vitest'

vi.mock('@tauri-apps/api/core', () => ({
	invoke: vi.fn(),
}))

const loadHook = async (isTauri: boolean) => {
	if (isTauri) {
		Object.defineProperty(window, '__TAURI_INTERNALS__', {
			value: {},
			configurable: true,
		})
	} else {
		delete (window as unknown as Record<string, unknown>).__TAURI_INTERNALS__
	}

	vi.resetModules()

	const {invoke} = await import('@tauri-apps/api/core')
	vi.mocked(invoke).mockResolvedValue(undefined)
	const {useZoomShortcuts} = await import('@/hooks/useZoomShortcuts.ts')

	return {useZoomShortcuts, invoke: vi.mocked(invoke)}
}

const pressKey = (key: string, modifiers: KeyboardEventInit = {}) => {
	const event = new KeyboardEvent('keydown', {key, cancelable: true, ...modifiers})
	window.dispatchEvent(event)
	return event
}

describe('useZoomShortcuts', () => {
	afterEach(() => {
		delete (window as unknown as Record<string, unknown>).__TAURI_INTERNALS__
	})

	it('does nothing outside Tauri', async () => {
		const {useZoomShortcuts, invoke} = await loadHook(false)

		renderHook(() => useZoomShortcuts())
		const event = pressKey('=', {ctrlKey: true})

		expect(invoke).not.toHaveBeenCalled()
		expect(event.defaultPrevented).toBe(false)
	})

	it('zooms in on Ctrl and "+"', async () => {
		const {useZoomShortcuts, invoke} = await loadHook(true)

		renderHook(() => useZoomShortcuts())
		const event = pressKey('=', {ctrlKey: true})

		expect(invoke).toHaveBeenCalledWith('zoom_in')
		expect(event.defaultPrevented).toBe(true)
	})

	it('zooms out on Ctrl and "-"', async () => {
		const {useZoomShortcuts, invoke} = await loadHook(true)

		renderHook(() => useZoomShortcuts())
		const event = pressKey('-', {ctrlKey: true})

		expect(invoke).toHaveBeenCalledWith('zoom_out')
		expect(event.defaultPrevented).toBe(true)
	})

	it('resets zoom on Ctrl and "0"', async () => {
		const {useZoomShortcuts, invoke} = await loadHook(true)

		renderHook(() => useZoomShortcuts())
		const event = pressKey('0', {metaKey: true})

		expect(invoke).toHaveBeenCalledWith('zoom_reset')
		expect(event.defaultPrevented).toBe(true)
	})

	it('ignores keys without Ctrl or Meta', async () => {
		const {useZoomShortcuts, invoke} = await loadHook(true)

		renderHook(() => useZoomShortcuts())
		const event = pressKey('=')

		expect(invoke).not.toHaveBeenCalled()
		expect(event.defaultPrevented).toBe(false)
	})

	it('removes the listener on unmount', async () => {
		const {useZoomShortcuts, invoke} = await loadHook(true)

		const {unmount} = renderHook(() => useZoomShortcuts())
		unmount()
		pressKey('=', {ctrlKey: true})

		expect(invoke).not.toHaveBeenCalled()
	})
})
