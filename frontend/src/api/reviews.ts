import type { Booking, Review, ReviewSave } from '../types'
import { api, upload } from './client'

export const REVIEWS_PAGE_SIZE = 10

export const getBarberReviews = (barberId: number, page: number) =>
  api<Review[]>(`/barbers/${barberId}/reviews?page=${page}&size=${REVIEWS_PAGE_SIZE}`)

export const getReplies = (reviewId: number) => api<Review[]>(`/reviews/${reviewId}/replies`)

export const createReview = (data: ReviewSave) => api<Review>('/reviews', 'POST', data)

export const updateReview = (id: number, data: ReviewSave) => api<Review>(`/reviews/${id}`, 'PATCH', data)

export const uploadReviewPhoto = (id: number, file: File) => upload<Review>(`/reviews/${id}/photo`, file)

export const replyToReview = (id: number, text: string) => api<Review>(`/reviews/${id}/replies`, 'POST', { text })

export const getPendingReviews = () => api<Booking[]>('/reviews/pending')

export const snoozeReview = (bookingId: number) => api<void>(`/reviews/pending/${bookingId}/snooze`, 'POST')
