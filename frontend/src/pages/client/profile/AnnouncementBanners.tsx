import styles from '../../../styles/Profile.module.css'
import type { Announcement } from '../../../types'
import { formatPeriod } from '../../../utils/date'

export default function AnnouncementBanners({ announcements }: { announcements: Announcement[] }) {
  return (
    <>
      {announcements.map((a) =>
        a.type === 'DAY_OFF' && a.offFrom && a.offTo ? (
          <p key={a.id} className={styles.dayOffBanner}>
            🚫 {formatPeriod(a.offFrom, a.offTo)} ishlamaydi
            {a.text && <><br />{a.text}</>}
          </p>
        ) : (
          <p key={a.id} className={styles.infoBanner}>
            {a.type === 'DISCOUNT' ? '🔥 ' : '📢 '}
            {a.text}
          </p>
        ),
      )}
    </>
  )
}
