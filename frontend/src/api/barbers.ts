import type {
  BarberDetails,
  BarberProfile,
  BarberProfileSave,
  BarberService,
  BarberServiceSave,
  NearbyBarber,
  NearbyQuery,
  PortfolioPhoto,
  Slot,
  WorkingDay,
} from '../types'
import { api, upload } from './client'

export function getNearbyBarbers(query: NearbyQuery) {
  const params = new URLSearchParams()
  for (const [key, value] of Object.entries(query)) {
    if (value !== undefined) params.set(key, String(value))
  }
  return api<NearbyBarber[]>(`/barbers/nearby?${params}`)
}

export const createProfile = (data: BarberProfileSave) => api<BarberProfile>('/barbers', 'POST', data)

export const getMyProfile = () => api<BarberProfile>('/barbers/me')

export const updateProfile = (data: BarberProfileSave) => api<BarberProfile>('/barbers/me', 'PUT', data)

export const uploadProfilePhoto = (file: File) => upload<BarberProfile>('/barbers/me/photo', file)

export const getMyServices = () => api<BarberService[]>('/barbers/me/services')

export const addService = (data: BarberServiceSave) => api<BarberService>('/barbers/me/services', 'POST', data)

export const updateService = (id: number, data: BarberServiceSave) =>
  api<BarberService>(`/barbers/me/services/${id}`, 'PUT', data)

export const setServiceActive = (id: number, active: boolean) =>
  api<BarberService>(`/barbers/me/services/${id}/active`, 'PATCH', { active })

export const deleteService = (id: number) => api<void>(`/barbers/me/services/${id}`, 'DELETE')

export const getMyPhotos = () => api<PortfolioPhoto[]>('/barbers/me/photos')

export const uploadPortfolioPhoto = (file: File) => upload<PortfolioPhoto>('/barbers/me/photos', file)

export const deletePortfolioPhoto = (id: number) => api<void>(`/barbers/me/photos/${id}`, 'DELETE')

export const getBarber = (id: number) => api<BarberDetails>(`/barbers/${id}`)

export const getBarberServices = (id: number) => api<BarberService[]>(`/barbers/${id}/services`)

export const getBarberPhotos = (id: number) => api<PortfolioPhoto[]>(`/barbers/${id}/photos`)

export function getSlots(barberId: number, date: string, serviceId?: number) {
  const service = serviceId === undefined ? '' : `&serviceId=${serviceId}`
  return api<Slot[]>(`/barbers/${barberId}/slots?date=${date}${service}`)
}

export const getWorkingHours = () => api<WorkingDay[]>('/barbers/me/working-hours')

export const saveWorkingHours = (week: WorkingDay[]) => api<WorkingDay[]>('/barbers/me/working-hours', 'PUT', week)

export const setHolidayMode = (until: string | null) => api<BarberProfile>('/barbers/me/holiday-mode', 'PUT', { until })
