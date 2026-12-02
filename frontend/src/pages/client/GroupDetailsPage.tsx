import { useCallback, useEffect, useState } from 'react'
import { useParams } from 'react-router-dom'
import { getGroupBooking, payAllSeats } from '../../api/groupBookings'
import EmptyState from '../../components/EmptyState'
import { useAsyncAction } from '../../hooks/useAsyncAction'
import formStyles from '../../styles/Form.module.css'
import paymentStyles from '../../styles/Payment.module.css'
import styles from '../../styles/Profile.module.css'
import { useBackButton } from '../../telegram/useBackButton'
import { shareLink } from '../../telegram/webApp'
import type { GroupBooking, PaymentProvider } from '../../types'
import { formatPrice } from '../../utils/format'
import GroupSummary from './group/GroupSummary'
import SeatList from './group/SeatList'

export default function GroupDetailsPage() {
  const id = Number(useParams().id)
  const [group, setGroup] = useState<GroupBooking | null>(null)
  useBackButton()

  const load = useCallback(() => {
    getGroupBooking(id)
      .then(setGroup)
      .catch(() => undefined)
  }, [id])

  useEffect(load, [load])

  const { run: payAll, busy } = useAsyncAction(async (provider: PaymentProvider) => setGroup(await payAllSeats(id, provider)))

  if (!group) return <EmptyState text="Yuklanmoqda..." />

  const share = () =>
    shareLink(group.inviteLink, `💍 ${group.title ?? "To'y"}: ${group.barber.displayName}da o'rningizni tanlang`)

  return (
    <div className={styles.root}>
      <GroupSummary group={group} />
      {group.own && group.status === 'OPEN' && (
        <button type="button" className={formStyles.secondaryButton} onClick={share}>
          📤 Taklif havolasini ulashish
        </button>
      )}
      <SeatList group={group} />
      <button type="button" className={styles.linkButton} onClick={load}>
        🔄 Yangilash
      </button>
      {group.own && group.unpaidDeposit > 0 && (
        <section className={styles.section}>
          <h2 className={styles.sectionTitle}>Hammasini men to'layman · {formatPrice(group.unpaidDeposit)}</h2>
          <div className={paymentStyles.providers}>
            <button type="button" className={paymentStyles.click} disabled={busy} onClick={() => payAll('CLICK')}>
              Click
            </button>
            <button type="button" className={paymentStyles.payme} disabled={busy} onClick={() => payAll('PAYME')}>
              Payme
            </button>
          </div>
        </section>
      )}
    </div>
  )
}
