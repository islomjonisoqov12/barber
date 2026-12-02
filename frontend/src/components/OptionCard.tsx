import styles from '../styles/OptionCard.module.css'

interface Props {
  icon: string
  title: string
  description: string
  selected?: boolean
  disabled?: boolean
  onClick: () => void
}

export default function OptionCard({ icon, title, description, selected, disabled, onClick }: Props) {
  return (
    <button
      type="button"
      className={`${styles.card} ${selected ? styles.selected : ''}`}
      disabled={disabled}
      onClick={onClick}
    >
      <span className={styles.icon}>{icon}</span>
      <span>
        <span className={styles.title}>{title}</span>
        <span className={styles.description}>{description}</span>
      </span>
    </button>
  )
}
