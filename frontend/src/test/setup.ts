import '@testing-library/jest-dom/vitest'
import {cleanup} from '@testing-library/react'
import {afterEach, beforeEach, vi} from 'vitest'

beforeEach(() => {
	localStorage.clear()
})

afterEach(async () => {
	cleanup()
	await new Promise((resolve) => setTimeout(resolve, 10))
})

// Chakra UI / next-themes rely on browser APIs that jsdom does not implement.
if (!window.matchMedia) {
	Object.defineProperty(window, 'matchMedia', {
		writable: true,
		value: (query: string) => ({
			matches: false,
			media: query,
			onchange: null,
			addListener: vi.fn(),
			removeListener: vi.fn(),
			addEventListener: vi.fn(),
			removeEventListener: vi.fn(),
			dispatchEvent: vi.fn(),
		}),
	})
}

class ResizeObserverMock {
	observe = vi.fn()
	unobserve = vi.fn()
	disconnect = vi.fn()
}

class IntersectionObserverMock {
	root = null
	rootMargin = ''
	thresholds = []

	observe = vi.fn()
	unobserve = vi.fn()
	disconnect = vi.fn()
	takeRecords = vi.fn(() => [])
}

if (!window.ResizeObserver) {
	Object.defineProperty(window, 'ResizeObserver', {
		writable: true,
		value: ResizeObserverMock,
	})
}

if (!window.IntersectionObserver) {
	Object.defineProperty(window, 'IntersectionObserver', {
		writable: true,
		value: IntersectionObserverMock,
	})
}

if (!window.HTMLElement.prototype.scrollIntoView) {
	window.HTMLElement.prototype.scrollIntoView = vi.fn()
}

if (!window.HTMLElement.prototype.hasPointerCapture) {
	window.HTMLElement.prototype.hasPointerCapture = vi.fn()
}

if (!window.HTMLElement.prototype.releasePointerCapture) {
	window.HTMLElement.prototype.releasePointerCapture = vi.fn()
}

if (!window.scrollTo) {
	window.scrollTo = vi.fn()
}
