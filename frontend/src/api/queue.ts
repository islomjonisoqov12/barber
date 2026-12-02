import type { Queue } from '../types'
import { api } from './client'

export const getQueue = (barberId: number) => api<Queue>(`/queue/${barberId}`)

export const joinQueue = (barberId: number) => api<Queue>(`/queue/${barberId}/join`, 'POST')

export const getMyQueue = () => api<Queue>('/barbers/me/queue')

export const addWalkIn = () => api<Queue>('/barbers/me/queue/walkin', 'POST')

export const callNext = () => api<Queue>('/barbers/me/queue/next', 'POST')

export const setWorking = (working: boolean) => api<Queue>('/barbers/me/working', 'POST', { working })
