import type { LiveView } from '../types'
import { api } from './client'

export const getCameraLink = () => api<{ url: string }>('/barbers/me/camera-link', 'POST')

export const sendLiveFrame = (token: string, imageBase64: string) =>
  api<void>('/camera/live', 'POST', { token, imageBase64 })

export const getLive = (barberId: number) => api<LiveView>(`/barbers/${barberId}/live`)
