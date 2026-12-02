import { useEffect, useState } from 'react'
import { FEED_PAGE_SIZE, getFeed } from '../../../api/announcements'
import styles from '../../../styles/Profile.module.css'
import type { Announcement } from '../../../types'
import { formatDate, formatPeriod } from '../../../utils/date'

// Day-offs and discounts of followed barbers, newest first
export default function AnnouncementFeed() {
  const [feed, setFeed] = useState<Announcement[]>([])
  const [page, setPage] = useState(0)
  const [hasMore, setHasMore] = useState(false)

  useEffect(() => {
    getFeed(page)
      .then((list) => {
        setFeed((loaded) => (page === 0 ? list : [...loaded, ...list]))
        setHasMore(list.length === FEED_PAGE_SIZE)
      })
      .catch(() => undefined)
  }, [page])

  return (
    <section className={styles.section}>
      <h2 className={styles.sectionTitle}>E'lonlar</h2>
      {feed.length === 0 && <p className={styles.meta}>E'lonlar yo'q</p>}
      {feed.map((a) => (
        <div key={a.id} className={styles.review}>
          <div className={styles.reviewHead}>
            <strong>{a.barber.displayName}</strong>
            <span className={styles.meta}>{formatDate(a.createdDate)}</span>
          </div>
          {a.type === 'DAY_OFF' && a.offFrom && a.offTo && <span>🚫 {formatPeriod(a.offFrom, a.offTo)} ishlamaydi</span>}
          <p className={styles.reviewText}>
            {a.type === 'DISCOUNT' && '🔥 '}
            {a.text}
          </p>
        </div>
      ))}
      {hasMore && (
        <button type="button" className={styles.linkButton} onClick={() => setPage((p) => p + 1)}>
          Ko'proq ko'rsatish
        </button>
      )}
    </section>
  )
}
