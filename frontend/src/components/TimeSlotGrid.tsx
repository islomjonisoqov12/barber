import styles from '../styles/Slots.module.css'
import type { Slot } from '../types'

interface Props {
  slots: Slot[] | null
  selected?: string | null
  onSelect: (time: string) => void
}

export default function TimeSlotGrid({ slots, selected, onSelect }: Props) {
  if (slots === null) return <p className={styles.note}>Yuklanmoqda...</p>
  if (slots.length === 0) return <p className={styles.note}>Bu kunga bo'sh vaqt yo'q</p>

  return (
    <div className={styles.grid}>
      {slots.map((slot) => (
        <button
          key={slot.time}
          type="button"
          disabled={slot.status !== 'FREE'}
          className={slot.time === selected ? styles.slotActive : styles[slot.status]}
          onClick={() => onSelect(slot.time)}
        >
          {slot.time}
          {slot.status === 'DAY_OFF' && <small className={styles.dayOff}>Dam olish</small>}
        </button>
      ))}
    </div>
  )
}
