import { createAnnouncement } from '../../../api/announcements'
import { useAsyncAction } from '../../../hooks/useAsyncAction'
import formStyles from '../../../styles/Form.module.css'
import profileStyles from '../../../styles/Profile.module.css'
import styles from '../../../styles/Stats.module.css'
import { confirm, webApp } from '../../../telegram/webApp'

const DISCOUNT_PERCENT = 20

export default function QuietHours({ hours }: { hours: number[] }) {
  const ranges = hours.map((hour) => `${hour}:00–${hour + 1}:00`).join(', ')
  const text = `${ranges} oralig'ida ${DISCOUNT_PERCENT}% chegirma! Bo'sh vaqtlarni bron qiling.`

  const { run: send, busy } = useAsyncAction(async () => {
    if (!(await confirm(`Obunachilarga chegirma e'loni yuborilsinmi?\n\n${text}`))) return
    await createAnnouncement({ type: 'DISCOUNT', text })
    webApp?.showAlert("Chegirma e'loni yuborildi")
  })

  if (hours.length === 0) return null
  return (
    <section className={styles.chart}>
      <h2 className={styles.chartTitle}>Bo'sh soatlar</h2>
      <p className={profileStyles.meta}>Eng kam mijoz keladigan vaqtlar: {ranges}</p>
      <button type="button" className={formStyles.secondaryButton} disabled={busy} onClick={send}>
        🔥 Obunachilarga {DISCOUNT_PERCENT}% chegirma yuborish
      </button>
    </section>
  )
}
