import { createReview, updateReview, uploadReviewPhoto } from '../api/reviews'
import type { Booking } from '../types'
import { useAsyncAction } from './useAsyncAction'

export interface ReviewDraft {
  rating: number
  text: string
  photo: File | null
}

// A rating given with the bot buttons already created the review, so it is updated instead
export function useReviewSubmit(booking: Booking | null, draft: ReviewDraft, onDone: () => void) {
  return useAsyncAction(async () => {
    if (!booking || draft.rating === 0) return
    const data = { rating: draft.rating, text: draft.text.trim() || undefined }
    const review = booking.reviewId
      ? await updateReview(booking.reviewId, data)
      : await createReview({ ...data, bookingId: booking.id })
    if (draft.photo) await uploadReviewPhoto(review.id, draft.photo)
    onDone()
  })
}
