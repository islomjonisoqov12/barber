import { useEffect, useState } from 'react'
import { getSoonHolidays } from '../../../api/holidays'
import styles from '../../../styles/MapPage.module.css'
import type { Holiday } from '../../../types'

// In the last 3 days before a holiday: queues grow, so clients are nudged to book ahead
export default function HolidayBanner() {
  const [holiday, setHoliday] = useState<Holiday | null>(null)

  useEffect(() => {
    getSoonHolidays()
      .then((list) => setHoliday(list[0] ?? null))
      .catch(() => undefined)
  }, [])

  if (!holiday) return null
  return <div className={styles.holidayBanner}>🌙 {holiday.name} oldidan navbat ko'p — oldindan bron qiling</div>
}
