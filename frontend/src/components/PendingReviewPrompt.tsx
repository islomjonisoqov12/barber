import { useEffect, useState } from 'react'
import { useLocation } from 'react-router-dom'
import { fileUrl } from '../api/client'
import { getPendingReviews, snoozeReview } from '../api/reviews'
import { type ReviewDraft, useReviewSubmit } from '../hooks/useReviewSubmit'
import formStyles from '../styles/Form.module.css'
import mapStyles from '../styles/MapPage.module.css'
import profileStyles from '../styles/Profile.module.css'
import type { Booking } from '../types'
import BottomSheet from './BottomSheet'
import ReviewForm from './ReviewForm'

const EMPTY_DRAFT: ReviewDraft = { rating: 0, text: '', photo: null }

// Shown once when the client opens the app and has a finished, unreviewed booking
export default function PendingReviewPrompt() {
  const [booking, setBooking] = useState<Booking | null>(null)
  const [draft, setDraft] = useState(EMPTY_DRAFT)
  const onReviewPage = useLocation().pathname.startsWith('/review/')

  useEffect(() => {
    getPendingReviews()
      .then((list) => setBooking(list[0] ?? null))
      .catch(() => undefined)
  }, [])

  const close = () => setBooking(null)
  const later = () => {
    if (booking) snoozeReview(booking.id).catch(() => undefined)
    close()
  }
  const { run: submit, busy } = useReviewSubmit(booking, draft, close)

  if (!booking || onReviewPage) return null
  return (
    <div className={profileStyles.overlay}>
      <BottomSheet onClose={later}>
        <div className={mapStyles.sheetHeader}>
          {booking.barber.photoUrl ? (
            <img className={mapStyles.sheetPhoto} src={fileUrl(booking.barber.photoUrl)} alt="" />
          ) : (
            <span className={mapStyles.sheetPhoto}>{booking.barber.displayName[0]}</span>
          )}
          <div>
            <h2 className={mapStyles.sheetName}>Seans qanday o'tdi?</h2>
            <p className={mapStyles.sheetMeta}>
              {booking.barber.displayName} · {booking.serviceName}
            </p>
          </div>
        </div>
        <div className={formStyles.root}>
          <ReviewForm draft={draft} onChange={setDraft} />
          <div className={formStyles.row}>
            <button type="button" className={formStyles.secondaryButton} onClick={later}>
              Keyinroq
            </button>
            <button type="button" className={profileStyles.primaryButton} disabled={busy || draft.rating === 0} onClick={submit}>
              Yuborish
            </button>
          </div>
        </div>
      </BottomSheet>
    </div>
  )
}
