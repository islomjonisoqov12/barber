import styles from '../styles/Slots.module.css'
import { dayLabel, nextDays } from '../utils/date'

const DAYS_AHEAD = 7

export default function DayPicker({ value, onChange }: { value: string; onChange: (date: string) => void }) {
  return (
    <div className={styles.days}>
      {nextDays(DAYS_AHEAD).map((date) => (
        <button
          key={date}
          type="button"
          className={date === value ? styles.dayActive : styles.day}
          onClick={() => onChange(date)}
        >
          {dayLabel(date)}
        </button>
      ))}
    </div>
  )
}
