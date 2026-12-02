import { useCallback, useEffect, useState } from 'react'
import { useParams } from 'react-router-dom'
import { getQueue } from '../../api/queue'
import EmptyState from '../../components/EmptyState'
import { loadLastLocation } from '../../hooks/useGeolocation'
import { usePolling } from '../../hooks/usePolling'
import styles from '../../styles/Queue.module.css'
import { useBackButton } from '../../telegram/useBackButton'
import type { Queue } from '../../types'
import { distanceKm, travelMinutes } from '../../utils/geo'

const POLL_MS = 5000

export default function MyQueuePage() {
  const barberId = Number(useParams().barberId)
  const [queue, setQueue] = useState<Queue | null>(null)
  useBackButton()

  const load = useCallback(() => getQueue(barberId).then(setQueue), [barberId])
  useEffect(() => {
    load().catch(() => undefined)
  }, [load])
  usePolling(load, POLL_MS)

  if (!queue) return <EmptyState text="Yuklanmoqda..." />
  if (!queue.myStatus) return <EmptyState text={`Siz ${queue.barberName} navbatida emassiz`} />

  return (
    <div className={styles.root}>
      <p className={styles.label}>{queue.barberName}</p>
      {queue.myStatus === 'IN_SERVICE' ? (
        <p className={styles.yourTurn}>✂️ Navbatingiz keldi!</p>
      ) : (
        <>
          <p className={styles.label}>Sizdan oldin</p>
          <p className={styles.bigNumber}>{queue.ahead}</p>
          <p className={styles.wait}>kishi · ~{queue.waitMinutes} daqiqa</p>
          <LeaveTimer queue={queue} />
        </>
      )}
      <p className={styles.note}>Har 5 soniyada yangilanadi</p>
    </div>
  )
}

function LeaveTimer({ queue }: { queue: Queue }) {
  const location = loadLastLocation()
  if (!location || queue.lat === null || queue.lng === null) return null

  const travel = travelMinutes(distanceKm(location, { lat: queue.lat, lng: queue.lng }))
  const spare = queue.waitMinutes - travel
  return spare <= 0 ? (
    <p className={styles.leaveNow}>🚶 Hozir yo'lga chiqing!</p>
  ) : (
    <p className={styles.leaveLater}>
      🕒 {spare} daqiqadan keyin chiqing
      <br />
      <small>Yo'l ~{travel} daqiqa</small>
    </p>
  )
}
