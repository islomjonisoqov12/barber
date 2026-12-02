import { useEffect, useState } from 'react'
import { BOOKINGS_PAGE_SIZE, getMyBookings } from '../../api/bookings'
import mapStyles from '../../styles/MapPage.module.css'
import styles from '../../styles/Profile.module.css'
import type { Booking, User } from '../../types'
import BookingCard from './bookings/BookingCard'
import SmartRemindersToggle from './bookings/SmartRemindersToggle'

type Tab = 'upcoming' | 'past'

export default function MyBookingsPage({ user, onUserChange }: { user: User; onUserChange: (user: User) => void }) {
  const [tab, setTab] = useState<Tab>('upcoming')
  const [page, setPage] = useState(0)
  const [bookings, setBookings] = useState<Booking[] | null>(null)
  const [hasMore, setHasMore] = useState(false)

  useEffect(() => {
    getMyBookings(tab, page)
      .then((list) => {
        setBookings((loaded) => (page === 0 || !loaded ? list : [...loaded, ...list]))
        setHasMore(list.length === BOOKINGS_PAGE_SIZE)
      })
      .catch(() => setBookings([]))
  }, [tab, page])

  const switchTab = (next: Tab) => {
    setTab(next)
    setPage(0)
    setBookings(null)
  }

  const replace = (changed: Booking) => setBookings((list) => list?.map((b) => (b.id === changed.id ? changed : b)) ?? null)

  return (
    <div className={styles.root}>
      <h1 className={styles.sectionTitle}>Bronlarim</h1>
      <div className={mapStyles.tabs}>
        <button type="button" className={tab === 'upcoming' ? mapStyles.tabActive : mapStyles.tab} onClick={() => switchTab('upcoming')}>
          Kelgusi
        </button>
        <button type="button" className={tab === 'past' ? mapStyles.tabActive : mapStyles.tab} onClick={() => switchTab('past')}>
          O'tgan
        </button>
      </div>
      {bookings === null && <p className={styles.meta}>Yuklanmoqda...</p>}
      {bookings?.length === 0 && (
        <p className={styles.meta}>{tab === 'upcoming' ? "Kelgusi bronlar yo'q" : "O'tgan bronlar yo'q"}</p>
      )}
      {bookings?.map((booking) => (
        <BookingCard key={booking.id} booking={booking} onChange={replace} />
      ))}
      {hasMore && (
        <button type="button" className={styles.linkButton} onClick={() => setPage((p) => p + 1)}>
          Ko'proq ko'rsatish
        </button>
      )}
      <SmartRemindersToggle user={user} onUserChange={onUserChange} />
    </div>
  )
}
