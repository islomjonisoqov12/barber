import styles from '../../../styles/Form.module.css'
import type { QueueEntry } from '../../../types'

const STATUS_LABELS = { WAITING: 'kutmoqda', IN_SERVICE: '✂️ xizmatda', DONE: 'tugadi' }

export default function QueueList({ entries }: { entries: QueueEntry[] }) {
  if (entries.length === 0) return <p className={styles.hint}>Navbat bo'sh</p>
  return (
    <ol className={styles.list}>
      {entries.map((entry, index) => (
        <li key={entry.id} className={styles.listItem}>
          <span>
            {index + 1}. {entry.client ? entry.client.firstName : 'Ilovasiz mijoz'}
            {entry.bookingId !== null && ' · 📅 bron'}
          </span>
          <span className={styles.hint}>{STATUS_LABELS[entry.status]}</span>
        </li>
      ))}
    </ol>
  )
}
