import styles from '../styles/EmptyState.module.css'

export default function EmptyState({ text }: { text: string }) {
  return <p className={styles.root}>{text}</p>
}
