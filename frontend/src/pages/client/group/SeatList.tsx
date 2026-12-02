import formStyles from '../../../styles/Form.module.css'
import styles from '../../../styles/Profile.module.css'
import type { Booking, GroupBooking } from '../../../types'
import { formatTime } from '../../../utils/date'
import { SEAT_LABELS, seatState } from './seatState'

interface Props {
  group: GroupBooking
  /** Join page: free seats get a "take" button */
  onTake?: (seat: Booking) => void
}

export default function SeatList({ group, onTake }: Props) {
  return (
    <section className={styles.section}>
      <h2 className={styles.sectionTitle}>O'rinlar</h2>
      {group.seats.map((seat, index) => {
        const state = seatState(seat, group)
        const paidByOrganizer = state === 'free' && seat.status === 'CONFIRMED'
        return (
          <div key={seat.id} className={formStyles.listItem}>
            <span>
              {index + 1}. {formatTime(seat.startTime)} · {state === 'free' ? '—' : seat.client.firstName}
              <br />
              <small className={formStyles.hint}>
                {SEAT_LABELS[state]}
                {paidByOrganizer && " · to'langan"}
              </small>
            </span>
            {onTake && state === 'free' && (
              <button type="button" className={formStyles.secondaryButton} onClick={() => onTake(seat)}>
                Shu o'rin
              </button>
            )}
          </div>
        )
      })}
    </section>
  )
}
