import { useEffect, useState } from 'react'
import { useNavigate, useParams, useSearchParams } from 'react-router-dom'
import { getBooking } from '../../api/bookings'
import EmptyState from '../../components/EmptyState'
import ReviewForm from '../../components/ReviewForm'
import { type ReviewDraft, useReviewSubmit } from '../../hooks/useReviewSubmit'
import styles from '../../styles/Form.module.css'
import { useBackButton } from '../../telegram/useBackButton'
import { useMainButton } from '../../telegram/useMainButton'
import { webApp } from '../../telegram/webApp'
import type { Booking } from '../../types'

export default function ReviewPage() {
  const bookingId = Number(useParams().bookingId)
  const [params] = useSearchParams()
  const navigate = useNavigate()
  const [booking, setBooking] = useState<Booking | null>(null)
  const [draft, setDraft] = useState<ReviewDraft>({ rating: Number(params.get('rating') ?? 0), text: '', photo: null })
  useBackButton()

  useEffect(() => {
    getBooking(bookingId)
      .then(setBooking)
      .catch(() => undefined)
  }, [bookingId])

  const { run: submit, busy } = useReviewSubmit(booking, draft, () => {
    webApp?.showAlert('Rahmat! Sharhingiz saqlandi')
    navigate(`/barbers/${booking?.barber.id}`, { replace: true })
  })
  useMainButton('Yuborish', submit, booking?.status === 'DONE' && draft.rating > 0 && !busy)

  if (!booking) return <EmptyState text="Yuklanmoqda..." />
  if (booking.status !== 'DONE') return <EmptyState text="Sharh faqat xizmat tugagandan keyin yoziladi" />

  return (
    <div className={styles.root}>
      <h1 className={styles.title}>{booking.barber.displayName}</h1>
      <p className={styles.hint}>Seans qanday o'tdi? {booking.serviceName}</p>
      <ReviewForm draft={draft} onChange={setDraft} />
    </div>
  )
}
