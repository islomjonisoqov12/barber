import type { FollowedBarber } from '../types'
import { api } from './client'

export const follow = (barberId: number) => api<void>(`/barbers/${barberId}/follow`, 'POST')

export const unfollow = (barberId: number) => api<void>(`/barbers/${barberId}/follow`, 'DELETE')

export function getFollows(location: { lat: number; lng: number } | null) {
  const query = location ? `?lat=${location.lat}&lng=${location.lng}` : ''
  return api<FollowedBarber[]>(`/me/follows${query}`)
}

export const setFollowNotify = (barberId: number, enabled: boolean) =>
  api<void>(`/me/follows/${barberId}/notify`, 'PATCH', { enabled })
