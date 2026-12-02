import { useCallback, useEffect, useState } from 'react'
import { getLive } from '../../../api/live'
import { usePolling } from '../../../hooks/usePolling'
import styles from '../../../styles/Camera.module.css'
import profileStyles from '../../../styles/Profile.module.css'
import type { LiveView } from '../../../types'

const POLL_MS = 10_000

// Shown only while the barber's waiting-area camera is on
export default function LiveCard({ barberId }: { barberId: number }) {
  const [view, setView] = useState<LiveView | null>(null)

  const load = useCallback(() => getLive(barberId).then(setView), [barberId])
  useEffect(() => {
    load().catch(() => undefined)
  }, [load])
  usePolling(load, POLL_MS)

  if (!view?.live || !view.imageUrl || !view.updatedAt) return null

  const secondsAgo = Math.max(0, Math.round((Date.now() - Date.parse(view.updatedAt)) / 1000))
  return (
    <section className={styles.liveCard}>
      <h2 className={profileStyles.sectionTitle}>Jonli ko'rinish</h2>
      <img className={styles.liveImage} src={view.imageUrl} alt="Kutish joyi" />
      <span className={styles.liveLabel}>● JONLI · {secondsAgo} soniya oldin</span>
      {view.peopleCount !== null && <span>Kamerada {view.peopleCount} kishi (AI)</span>}
      <span className={profileStyles.meta}>
        Navbatda {view.queueCount} kishi{view.aiCounted && ' · 🤖 AI hisobladi'}
      </span>
    </section>
  )
}
