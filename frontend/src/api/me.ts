import type { Gender, Role, User } from '../types'
import { api } from './client'

export const getMe = () => api<User>('/me')

export const chooseRole = (role: Role) => api<User>('/me/role', 'POST', { role })

export const updateGender = (gender: Gender) => api<User>('/me/gender', 'PATCH', { gender })

export const setSmartReminders = (enabled: boolean) => api<User>('/me/smart-reminders', 'PATCH', { enabled })
