import { useCallback, useState } from 'react'
import { getMe } from '../../api/me'
import { usePolling } from '../../hooks/usePolling'
import styles from '../../styles/Prompt.module.css'
import { useMainButton } from '../../telegram/useMainButton'
import { webApp } from '../../telegram/webApp'
import type { User } from '../../types'

type Status = 'idle' | 'waiting' | 'declined'

const POLL_INTERVAL_MS = 2000

export default function PhonePage({ onVerified }: { onVerified: (user: User) => void }) {
  const [status, setStatus] = useState<Status>('idle')

  const shareContact = useCallback(() => {
    webApp?.requestContact((shared) => setStatus(shared ? 'waiting' : 'declined'))
  }, [])

  useMainButton('📱 Raqamni ulashish', shareContact, status !== 'waiting')

  usePolling(
    async () => {
      const me = await getMe()
      if (me.phoneVerified) onVerified(me)
    },
    POLL_INTERVAL_MS,
    status === 'waiting',
  )

  return (
    <div className={styles.root}>
      <div className={styles.icon}>📱</div>
      <h1 className={styles.title}>Telefon raqamni tasdiqlash</h1>
      <p className={styles.text}>
        Bron qilish va eslatmalar olish uchun raqamingiz kerak. Raqam Telegram orqali tasdiqlanadi.
      </p>
      {status === 'waiting' && <p className={styles.hint}>Raqam tekshirilmoqda...</p>}
      {status === 'declined' && (
        <p className={styles.hint}>Raqamni ulashmasangiz, ilovadan foydalanib bo'lmaydi.</p>
      )}
    </div>
  )
}
