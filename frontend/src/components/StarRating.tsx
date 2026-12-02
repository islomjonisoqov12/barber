import styles from '../styles/StarRating.module.css'

interface Props {
  value: number
  onChange?: (value: number) => void
}

export default function StarRating({ value, onChange }: Props) {
  if (!onChange) {
    return <span className={styles.static}>{'★'.repeat(value) + '☆'.repeat(5 - value)}</span>
  }
  return (
    <div className={styles.input}>
      {[1, 2, 3, 4, 5].map((star) => (
        <button
          key={star}
          type="button"
          className={star <= value ? styles.starOn : styles.star}
          onClick={() => onChange(star)}
          aria-label={`${star} yulduz`}
        >
          ★
        </button>
      ))}
    </div>
  )
}
