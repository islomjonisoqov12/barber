import { useCallback, useEffect, useState } from 'react'
import { createHoliday, deleteHoliday, getHolidays } from '../../api/holidays'
import { useAsyncAction } from '../../hooks/useAsyncAction'
import formStyles from '../../styles/Form.module.css'
import styles from '../../styles/Stats.module.css'
import { confirm } from '../../telegram/webApp'
import type { Holiday } from '../../types'
import { formatDate, isoDate } from '../../utils/date'

// Eid dates move every year, so the admin keeps the holiday list current
export default function HolidaysCard() {
  const [holidays, setHolidays] = useState<Holiday[]>([])
  const [name, setName] = useState('')
  const [date, setDate] = useState(isoDate())

  const load = useCallback(() => {
    getHolidays()
      .then(setHolidays)
      .catch(() => undefined)
  }, [])

  useEffect(load, [load])

  const { run: add, busy } = useAsyncAction(async () => {
    await createHoliday(name.trim(), date)
    setName('')
    load()
  })

  const { run: remove } = useAsyncAction(async (holiday: Holiday) => {
    if (!(await confirm(`${holiday.name} (${formatDate(holiday.date)}) o'chirilsinmi?`))) return
    await deleteHoliday(holiday.id)
    load()
  })

  return (
    <section className={styles.root}>
      <h2 className={formStyles.label}>🌙 Bayramlar</h2>
      <p className={formStyles.hint}>7 kun oldin mijozlar va sartaroshlarga ogohlantirish boradi.</p>
      <div className={formStyles.row}>
        <input className={formStyles.input} placeholder="Nomi" maxLength={64} value={name} onChange={(e) => setName(e.target.value)} />
        <input className={formStyles.input} type="date" min={isoDate()} value={date} onChange={(e) => setDate(e.target.value)} />
        <button type="button" className={formStyles.secondaryButton} disabled={!name.trim() || busy} onClick={add}>
          Qo'shish
        </button>
      </div>
      {holidays.map((holiday) => (
        <div key={holiday.id} className={formStyles.listItem}>
          <span>
            {holiday.name} · {formatDate(holiday.date)}
          </span>
          <button type="button" className={formStyles.secondaryButton} onClick={() => remove(holiday)} aria-label="O'chirish">
            🗑
          </button>
        </div>
      ))}
    </section>
  )
}
