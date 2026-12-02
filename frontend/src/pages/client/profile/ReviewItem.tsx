import { useState } from 'react'
import { fileUrl } from '../../../api/client'
import { getReplies, replyToReview } from '../../../api/reviews'
import StarRating from '../../../components/StarRating'
import { useAsyncAction } from '../../../hooks/useAsyncAction'
import formStyles from '../../../styles/Form.module.css'
import styles from '../../../styles/Profile.module.css'
import type { Review } from '../../../types'
import { formatDate } from '../../../utils/date'

// canReply: the viewer is the review author or the barber
export default function ReviewItem({ review, canReply }: { review: Review; canReply: boolean }) {
  const [replies, setReplies] = useState<Review[] | null>(null)
  const [replyCount, setReplyCount] = useState(review.replyCount)
  const [text, setText] = useState('')

  const loadReplies = () =>
    getReplies(review.id)
      .then((list) => {
        setReplies(list)
        setReplyCount(list.length)
      })
      .catch(() => undefined)

  const toggleReplies = () => (replies ? setReplies(null) : loadReplies())

  const { run: send, busy } = useAsyncAction(async () => {
    await replyToReview(review.id, text.trim())
    setText('')
    await loadReplies()
  })

  return (
    <div className={styles.review}>
      <ReviewBody review={review} />
      {replyCount > 0 && (
        <button type="button" className={styles.linkButton} onClick={toggleReplies}>
          {replies ? 'Javoblarni yashirish' : `💬 ${replyCount} ta javob`}
        </button>
      )}
      {replies?.map((reply) => (
        <div key={reply.id} className={styles.reply}>
          <ReviewBody review={reply} />
        </div>
      ))}
      {canReply && (
        <div className={styles.replyForm}>
          <input
            className={formStyles.input}
            placeholder="Javob yozish..."
            maxLength={500}
            value={text}
            onChange={(e) => setText(e.target.value)}
          />
          <button type="button" className={formStyles.secondaryButton} disabled={busy || !text.trim()} onClick={send}>
            ➤
          </button>
        </div>
      )}
    </div>
  )
}

function ReviewBody({ review }: { review: Review }) {
  return (
    <>
      <div className={styles.reviewHead}>
        <strong>{review.byBarber ? `✂️ ${review.author.firstName}` : review.author.firstName}</strong>
        <span className={styles.meta}>{formatDate(review.createdDate)}</span>
      </div>
      {review.rating !== null && (
        <div className={styles.reviewHead}>
          <StarRating value={review.rating} />
          <span className={styles.verified}>✔ Tasdiqlangan mijoz</span>
        </div>
      )}
      {review.text && <p className={styles.reviewText}>{review.text}</p>}
      {review.photoUrl && <img className={styles.reviewPhoto} src={fileUrl(review.photoUrl)} alt="" />}
    </>
  )
}
