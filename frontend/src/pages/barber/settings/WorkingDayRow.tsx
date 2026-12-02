import styles from '../../../styles/Form.module.css'
import type { WorkingDay } from '../../../types'

const DAY_NAMES = ['', 'Dushanba', 'Seshanba', 'Chorshanba', 'Payshanba', 'Juma', 'Shanba', 'Yakshanba']

interface Props {
  day: WorkingDay
  onChange: (day: WorkingDay) => void
}

export default function WorkingDayRow({ day, onChange }: Props) {
  const set = (patch: Partial<WorkingDay>) => onChange({ ...day, ...patch })
  const time = (value: string | null) => value?.slice(0, 5) ?? ''
  const timeOrNull = (value: string) => (value === '' ? null : value)

  return (
    <div className={styles.field}>
      <label className={styles.listItem}>
        <strong>{DAY_NAMES[day.dayOfWeek]}</strong>
        <span>
          {day.open ? 'Ochiq' : 'Dam olish'}{' '}
          <input type="checkbox" checked={day.open} onChange={(e) => set({ open: e.target.checked })} />
        </span>
      </label>
      {day.open && (
        <>
          <div className={styles.row}>
            <input
              className={styles.input}
              type="time"
              aria-label="Ish boshlanishi"
              value={time(day.openTime)}
              onChange={(e) => set({ openTime: timeOrNull(e.target.value) })}
            />
            <input
              className={styles.input}
              type="time"
              aria-label="Ish tugashi"
              value={time(day.closeTime)}
              onChange={(e) => set({ closeTime: timeOrNull(e.target.value) })}
            />
          </div>
          <span className={styles.label}>Tushlik tanaffusi (ixtiyoriy)</span>
          <div className={styles.row}>
            <input
              className={styles.input}
              type="time"
              aria-label="Tanaffus boshlanishi"
              value={time(day.breakFrom)}
              onChange={(e) => set({ breakFrom: timeOrNull(e.target.value) })}
            />
            <input
              className={styles.input}
              type="time"
              aria-label="Tanaffus tugashi"
              value={time(day.breakTo)}
              onChange={(e) => set({ breakTo: timeOrNull(e.target.value) })}
            />
          </div>
        </>
      )}
    </div>
  )
}
