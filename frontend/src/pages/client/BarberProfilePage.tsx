import { useNavigate, useParams } from 'react-router-dom'
import { follow, unfollow } from '../../api/follows'
import { joinQueue } from '../../api/queue'
import EmptyState from '../../components/EmptyState'
import { useAsyncAction } from '../../hooks/useAsyncAction'
import { useBarberProfile } from '../../hooks/useBarberProfile'
import formStyles from '../../styles/Form.module.css'
import styles from '../../styles/Profile.module.css'
import { useBackButton } from '../../telegram/useBackButton'
import { useMainButton } from '../../telegram/useMainButton'
import type { BarberDetails, User } from '../../types'
import { formatQueue } from '../../utils/format'
import AnnouncementBanners from './profile/AnnouncementBanners'
import GallerySection from './profile/GallerySection'
import LiveCard from './profile/LiveCard'
import ProfileHeader from './profile/ProfileHeader'
import ReviewsSection from './profile/ReviewsSection'
import ServicesSection from './profile/ServicesSection'
import SlotsSection from './profile/SlotsSection'

export default function BarberProfilePage({ user }: { user: User }) {
  const id = Number(useParams().id)
  const { data, failed, reload } = useBarberProfile(id)
  useBackButton()

  if (failed) return <EmptyState text="Sartarosh topilmadi" />
  if (!data) return <EmptyState text="Yuklanmoqda..." />

  const { barber, services, photos, announcements } = data
  return (
    <div className={styles.root}>
      <ProfileHeader barber={barber} />
      <LiveCard barberId={id} />
      <AnnouncementBanners announcements={announcements} />
      {user.role === 'CLIENT' ? (
        <ClientActions barber={barber} onChange={reload} />
      ) : (
        <>
          <p className={styles.queueText}>{formatQueue(barber)}</p>
          <SlotsSection barberId={id} />
        </>
      )}
      <ServicesSection services={services} />
      <GallerySection photos={photos} />
      <ReviewsSection barberId={id} total={barber.ratingCount} viewerId={user.id} viewerIsBarber={barber.own} />
    </div>
  )
}

function ClientActions({ barber, onChange }: { barber: BarberDetails; onChange: () => Promise<unknown> }) {
  const navigate = useNavigate()
  const book = (date?: string, time?: string) =>
    navigate(`/barbers/${barber.id}/book${date && time ? `?date=${date}&time=${time}` : ''}`)

  useMainButton('📅 Bron qilish', () => book())

  const { run: join, busy: joining } = useAsyncAction(async () => {
    await joinQueue(barber.id)
    navigate(`/queue/${barber.id}`)
  })

  const { run: toggleFollow, busy } = useAsyncAction(async () => {
    await (barber.following ? unfollow(barber.id) : follow(barber.id))
    await onChange()
  })

  return (
    <>
      <div className={styles.queueCard}>
        <p className={styles.queueText}>{formatQueue(barber)}</p>
        <button type="button" className={styles.primaryButton} disabled={joining || !barber.workingNow} onClick={join}>
          🏃 Navbatga yozilish (hozir)
        </button>
        {!barber.workingNow && <p className={styles.meta}>Sartarosh hozir ishlamayapti</p>}
      </div>
      <button type="button" className={formStyles.secondaryButton} disabled={busy} onClick={toggleFollow}>
        {barber.following ? 'Obunani bekor qilish' : "➕ Obuna bo'lish"}
      </button>
      {barber.groupBookingEnabled && (
        <button type="button" className={formStyles.secondaryButton} onClick={() => navigate(`/barbers//group`)}>
          💍 To'y paketi
        </button>
      )}
      <SlotsSection barberId={barber.id} onPick={book} />
    </>
  )
}
