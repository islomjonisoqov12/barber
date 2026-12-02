import { useCallback, useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { addWalkIn, callNext, getMyQueue, setWorking } from '../../api/queue'
import EmptyState from '../../components/EmptyState'
import { usePolling } from '../../hooks/usePolling'
import formStyles from '../../styles/Form.module.css'
import styles from '../../styles/Panel.module.css'
import type { Queue } from '../../types'
import CheckinButton from './panel/CheckinButton'
import QueueList from './panel/QueueList'
import TodayBookings from './panel/TodayBookings'

const POLL_MS = 5000

export default function PanelPage() {
  const [queue, setQueue] = useState<Queue | null>(null)
  const [busy, setBusy] = useState(false)
  // Bumped after actions that change bookings (check-in, finishing a booked client)
  const [bookingsVersion, setBookingsVersion] = useState(0)
  const navigate = useNavigate()

  const load = useCallback(() => getMyQueue().then(setQueue), [])
  useEffect(() => {
    load().catch(() => undefined)
  }, [load])
  usePolling(load, POLL_MS)

  const run = (action: () => Promise<Queue>) => {
    setBusy(true)
    action()
      .then((updated) => {
        setQueue(updated)
        setBookingsVersion((v) => v + 1)
      })
      .catch(() => undefined)
      .finally(() => setBusy(false))
  }

  if (!queue) return <EmptyState text="Yuklanmoqda..." />

  return (
    <div className={styles.root}>
      <div className={styles.header}>
        <h1 className={styles.title}>{queue.barberName}</h1>
        <button
          type="button"
          className={queue.workingNow ? styles.toggleOn : styles.toggle}
          disabled={busy}
          onClick={() => run(() => setWorking(!queue.workingNow))}
        >
          {queue.workingNow ? '🟢 Ishdaman' : '⚪ Ishni boshlash'}
        </button>
      </div>
      <p className={styles.summary}>
        Navbatda {queue.size} kishi · ~{queue.waitMinutes} daqiqa · o'rtacha {queue.avgServiceMinutes} daq
      </p>
      <div className={styles.bigButtons}>
        <button type="button" className={styles.bigButton} disabled={busy} onClick={() => run(addWalkIn)}>
          ➕ Mijoz keldi
        </button>
        <button type="button" className={styles.bigButton} disabled={busy || queue.size === 0} onClick={() => run(callNext)}>
          ✅ Keyingisi
        </button>
      </div>
      <CheckinButton onCheckedIn={() => run(getMyQueue)} />
      <QueueList entries={queue.entries ?? []} />
      <h2 className={styles.sectionTitle}>Bugungi bronlar</h2>
      <TodayBookings refreshKey={bookingsVersion} />
      <div className={styles.links}>
        <button type="button" className={formStyles.secondaryButton} onClick={() => navigate('/stats')}>
          📊 Statistika
        </button>
        <button type="button" className={formStyles.secondaryButton} onClick={() => navigate('/announce')}>
          📢 E'lon qilish
        </button>
        <button type="button" className={formStyles.secondaryButton} onClick={() => navigate(`/barbers/${queue.barberId}`)}>
          👁 Profilim
        </button>
        <button type="button" className={formStyles.secondaryButton} onClick={() => navigate('/camera-setup')}>
          📷 Jonli kamera
        </button>
        <button type="button" className={formStyles.secondaryButton} onClick={() => navigate('/services')}>
          ✂️ Xizmatlarim
        </button>
        <button type="button" className={formStyles.secondaryButton} onClick={() => navigate('/settings')}>
          ⚙️ Sozlamalar
        </button>
      </div>
    </div>
  )
}
