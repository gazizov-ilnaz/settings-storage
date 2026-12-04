import type {Application} from '@/types/Applicaton.ts'
import type {Setting} from '@/types/Setting.ts'
import type {User} from '@/types/User.ts'

export const makeUser = (overrides: Partial<User> = {}): User => ({
	id: 1,
	login: 'john',
	email: 'john@example.com',
	role: 'USER',
	firstName: 'John',
	lastName: 'Doe',
	...overrides,
})

export const makeApplication = (overrides: Partial<Application> = {}): Application => ({
	id: 1,
	name: 'App 1',
	...overrides,
})

export const makeSetting = (overrides: Partial<Setting> = {}): Setting => ({
	id: 1,
	name: 'theme',
	value: 'dark',
	...overrides,
})
