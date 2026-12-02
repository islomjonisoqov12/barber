import type { ReviewDraft } from '../hooks/useReviewSubmit'
import styles from '../styles/Form.module.css'
import StarRating from './StarRating'

interface Props {
  draft: ReviewDraft
  onChange: (draft: ReviewDraft) => void
}

export default function ReviewForm({ draft, onChange }: Props) {
  return (
    <>
      <StarRating value={draft.rating} onChange={(rating) => onChange({ ...draft, rating })} />
      <textarea
        className={styles.textarea}
        maxLength={500}
        placeholder="Izoh (ixtiyoriy)"
        value={draft.text}
        onChange={(e) => onChange({ ...draft, text: e.target.value })}
      />
      <label className={styles.secondaryButton}>
        {draft.photo ? `📷 ${draft.photo.name}` : '📷 Rasm qo\'shish'}
        <input
          className={styles.hiddenInput}
          type="file"
          accept="image/jpeg,image/png,image/webp"
          onChange={(e) => onChange({ ...draft, photo: e.target.files?.[0] ?? null })}
        />
      </label>
    </>
  )
}
