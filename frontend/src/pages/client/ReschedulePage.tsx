import { useEffect, useState } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import { getBooking, rescheduleBooking } from '../../api/bookings'
import DayPicker from '../../components/DayPicker'
import EmptyState from '../../components/EmptyState'
import TimeSlotGrid from '../../components/TimeSlotGrid'
import { useAsyncAction } from '../../hooks/useAsyncAction'
import { useSlots } from '../../hooks/useSlots'
import styles from '../../styles/Profile.module.css'
import { useBackButton } from '../../telegram/useBackButton'
import { useMainButton } from '../../telegram/useMainButton'
import type { Booking } from '../../types'
import { formatPeriod, isoDate, toInstant } from '../../utils/date'

export default function ReschedulePage() {
  const id = Number(useParams().id)
  const [booking, setBooking] = useState<Booking | null>(null)
  useBackButton()

  useEffect(() => {
    getBooking(id)
      .then(setBooking)
      .catch(() => undefined)
  }, [id])

  if (!booking) return <EmptyState text="Yuklanmoqda..." />
  return <RescheduleForm booking={booking} />
}

function RescheduleForm({ booking }: { booking: Booking }) {
  const navigate = useNavigate()
  const [date, setDate] = useState(() => isoDate(new Date(booking.startTime)))
  const [time, setTime] = useState<string | null>(null)
  const slots = useSlots(booking.barber.id, date, booking.serviceId)

  const { run: save, busy } = useAsyncAction(async () => {
    if (!time) return
    await rescheduleBooking(booking.id, toInstant(date, time))
    navigate(-1)
  })

  useMainButton(time ? `${time} ga o'tkazish` : 'Yangi vaqtni tanlang', save, time !== null && !busy)

  return (
    <div className={styles.root}>
      <h1 className={styles.name}>{booking.barber.displayName}</h1>
      <p className={styles.meta}>
        {booking.serviceName} · hozir: {formatPeriod(booking.startTime, booking.endTime)}
      </p>
      <section className={styles.section}>
        <h2 className={styles.sectionTitle}>Yangi vaqt</h2>
        <DayPicker
          value={date}
          onChange={(newDate) => {
            setDate(newDate)
            setTime(null)
          }}
        />
        <TimeSlotGrid slots={slots} selected={time} onSelect={setTime} />
      </section>
    </div>
  )
}
