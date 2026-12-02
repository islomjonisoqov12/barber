import { useEffect, useState } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import { getGroupInvite, takeSeat } from '../../api/groupBookings'
import EmptyState from '../../components/EmptyState'
import { useAsyncAction } from '../../hooks/useAsyncAction'
import styles from '../../styles/Profile.module.css'
import { useBackButton } from '../../telegram/useBackButton'
import type { Booking, GroupBooking } from '../../types'
import GroupSummary from './group/GroupSummary'
import SeatList from './group/SeatList'

// A friend opened the invite link: picks a free seat and pays their own deposit
export default function GroupJoinPage() {
  const code = useParams().code ?? ''
  const navigate = useNavigate()
  const [group, setGroup] = useState<GroupBooking | null>(null)
  const [failed, setFailed] = useState(false)
  useBackButton()

  useEffect(() => {
    getGroupInvite(code)
      .then(setGroup)
      .catch(() => setFailed(true))
  }, [code])

  const { run: take } = useAsyncAction(async (seat: Booking) => {
    const mine = await takeSeat(code, seat.id)
    navigate(mine.status === 'PENDING_PAYMENT' ? `/pay/${mine.id}` : `/bookings/${mine.id}`, { replace: true })
  })

  if (failed) return <EmptyState text="Taklif havolasi eskirgan" />
  if (!group) return <EmptyState text="Yuklanmoqda..." />

  return (
    <div className={styles.root}>
      <GroupSummary group={group} />
      <p className={styles.meta}>{group.organizer.firstName} sizni taklif qildi. O'zingizga qulay o'rinni tanlang.</p>
      <SeatList group={group} onTake={group.own ? undefined : take} />
    </div>
  )
}
