import type { Announcement, AnnouncementSave } from '../types'
import { api } from './client'

export const FEED_PAGE_SIZE = 20

export const getBarberAnnouncements = (barberId: number) =>
  api<Announcement[]>(`/barbers/${barberId}/announcements`)

export const createAnnouncement = (data: AnnouncementSave) =>
  api<Announcement>('/barbers/me/announcements', 'POST', data)

export const getFeed = (page: number) =>
  api<Announcement[]>(`/follows/announcements?page=${page}&size=${FEED_PAGE_SIZE}`)
