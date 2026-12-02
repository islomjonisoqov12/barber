import { useState } from 'react'
import { setHolidayMode } from '../../../api/barbers'
import { useAsyncAction } from '../../../hooks/useAsyncAction'
import styles from '../../../styles/Form.module.css'
import { useMainButton } from '../../../telegram/useMainButton'
import { formatDate, isoDate } from '../../../utils/date'

const MAX_DAYS = 30

interface Props {
  until: string | null
  onDone: () => void
}

export default function HolidayModeStep({ until, onDone }: Props) {
  const today = isoDate()
  const [date, setDate] = useState(until ?? today)
  const { run: save, busy } = useAsyncAction(async (value: string | null) => {
    await setHolidayMode(value)
    onDone()
  })

  useMainButton('🌙 Yoqish', () => save(date), !busy && date >= today)

  return (
    <>
      <h1 className={styles.title}>Bayram rejimi</h1>
      <p className={styles.hint}>
        Bayram oldidan mijozlar ko'payadi. Yoqilsa, tanlangan kungacha har kuni 08:00–23:00, tanaffussiz bron qabul
        qilasiz.
      </p>
      {until && <p className={styles.hint}>Hozir yoqilgan: {formatDate(until)} gacha</p>}
      <label className={styles.field}>
        <span className={styles.label}>Qaysi kungacha</span>
        <input
          className={styles.input}
          type="date"
          min={today}
          max={isoDate(new Date(Date.now() + MAX_DAYS * 86_400_000))}
          value={date}
          onChange={(e) => setDate(e.target.value)}
        />
      </label>
      {until && (
        <button type="button" className={styles.secondaryButton} disabled={busy} onClick={() => save(null)}>
          O'chirish
        </button>
      )}
    </>
  )
}
