import profileStyles from '../../../styles/Profile.module.css'
import styles from '../../../styles/Stats.module.css'
import type { HolidayInsight } from '../../../types'
import { formatDate } from '../../../utils/date'

// Last year's rush before the same holiday, next to an ordinary week
export default function HolidayInsightCard({ insight }: { insight: HolidayInsight | null }) {
  if (!insight) return null
  const { lastYearBookings: rush, usualWeekBookings: usual } = insight
  const times = rush !== null && usual ? Math.round((rush / usual) * 10) / 10 : null

  return (
    <section className={styles.chart}>
      <h2 className={styles.chartTitle}>
        🌙 {insight.holidayName} · {formatDate(insight.holidayDate)}
      </h2>
      {rush === null ? (
        <p className={profileStyles.meta}>O'tgan yilgi ma'lumot yo'q.</p>
      ) : (
        <p className={profileStyles.meta}>
          O'tgan yili bayramdan oldingi haftada {rush} ta bron bo'lgan (oddiy haftada ~{usual ?? 0})
          {times !== null && times > 1 && ` — ${times} barobar ko'p`}. Sozlamalarda bayram rejimini yoqib, ko'proq
          mijoz qabul qilishingiz mumkin.
        </p>
      )}
    </section>
  )
}
