import type { Holiday } from '../types'
import { api } from './client'

export const getSoonHolidays = () => api<Holiday[]>('/holidays/soon')

export const getHolidays = () => api<Holiday[]>('/admin/holidays?size=50')

export const createHoliday = (name: string, date: string) => api<Holiday>('/admin/holidays', 'POST', { name, date })

export const deleteHoliday = (id: number) => api<void>(`/admin/holidays/${id}`, 'DELETE')
