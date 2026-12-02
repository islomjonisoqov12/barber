import { useEffect, useState } from 'react'
import { getFollows } from '../../api/follows'
import { loadLastLocation } from '../../hooks/useGeolocation'
import styles from '../../styles/Profile.module.css'
import type { FollowedBarber } from '../../types'
import AnnouncementFeed from './follows/AnnouncementFeed'
import FollowRow from './follows/FollowRow'

export default function FollowsPage() {
  const [barbers, setBarbers] = useState<FollowedBarber[] | null>(null)

  useEffect(() => {
    getFollows(loadLastLocation())
      .then(setBarbers)
      .catch(() => setBarbers([]))
  }, [])

  const replace = (changed: FollowedBarber) =>
    setBarbers((list) => list?.map((b) => (b.id === changed.id ? changed : b)) ?? null)

  return (
    <div className={styles.root}>
      <AnnouncementFeed />
      <section className={styles.section}>
        <h1 className={styles.sectionTitle}>Obunalarim</h1>
        {barbers === null && <p className={styles.meta}>Yuklanmoqda...</p>}
        {barbers?.length === 0 && <p className={styles.meta}>Hali hech kimga obuna bo'lmagansiz</p>}
        {barbers?.map((barber) => (
          <FollowRow
            key={barber.id}
            barber={barber}
            onChange={replace}
            onUnfollowed={(id) => setBarbers((list) => list?.filter((b) => b.id !== id) ?? null)}
          />
        ))}
      </section>
    </div>
  )
}
