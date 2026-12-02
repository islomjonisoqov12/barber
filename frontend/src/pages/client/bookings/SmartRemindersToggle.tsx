import { setSmartReminders } from '../../../api/me'
import { useAsyncAction } from '../../../hooks/useAsyncAction'
import styles from '../../../styles/Form.module.css'
import type { User } from '../../../types'

export default function SmartRemindersToggle({ user, onUserChange }: { user: User; onUserChange: (user: User) => void }) {
  const { run: toggle, busy } = useAsyncAction(async () => onUserChange(await setSmartReminders(!user.smartReminders)))

  return (
    <label className={styles.listItem}>
      <span>
        🔔 Aqlli eslatmalar
        <br />
        <small className={styles.hint}>Odatdagi soch olish vaqtingiz yaqinlashganda bo'sh vaqtni taklif qilamiz</small>
      </span>
      <input type="checkbox" checked={user.smartReminders} disabled={busy} onChange={toggle} />
    </label>
  )
}
