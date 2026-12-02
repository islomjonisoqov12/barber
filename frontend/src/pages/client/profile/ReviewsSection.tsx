import { useEffect, useState } from 'react'
import { getBarberReviews, REVIEWS_PAGE_SIZE } from '../../../api/reviews'
import styles from '../../../styles/Profile.module.css'
import type { Review } from '../../../types'
import ReviewItem from './ReviewItem'

interface Props {
  barberId: number
  total: number
  viewerId: number
  viewerIsBarber: boolean
}

export default function ReviewsSection({ barberId, total, viewerId, viewerIsBarber }: Props) {
  const [reviews, setReviews] = useState<Review[]>([])
  const [page, setPage] = useState(0)
  const [hasMore, setHasMore] = useState(false)

  useEffect(() => {
    getBarberReviews(barberId, page)
      .then((list) => {
        setReviews((loaded) => (page === 0 ? list : [...loaded, ...list]))
        setHasMore(list.length === REVIEWS_PAGE_SIZE)
      })
      .catch(() => undefined)
  }, [barberId, page])

  return (
    <section className={styles.section}>
      <h2 className={styles.sectionTitle}>Sharhlar ({total})</h2>
      {reviews.length === 0 && <p className={styles.meta}>Hali sharh yo'q</p>}
      {reviews.map((review) => (
        <ReviewItem key={review.id} review={review} canReply={viewerIsBarber || review.author.id === viewerId} />
      ))}
      {hasMore && (
        <button type="button" className={styles.linkButton} onClick={() => setPage((p) => p + 1)}>
          Ko'proq ko'rsatish
        </button>
      )}
    </section>
  )
}
