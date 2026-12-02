import { useEffect, useState } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import { getBarber, getBarberServices } from '../../api/barbers'
import { createGroupBooking } from '../../api/groupBookings'
import DayPicker from '../../components/DayPicker'
import EmptyState from '../../components/EmptyState'
import { useAsyncAction } from '../../hooks/useAsyncAction'
import styles from '../../styles/Booking.module.css'
import formStyles from '../../styles/Form.module.css'
import profileStyles from '../../styles/Profile.module.css'
import { useBackButton } from '../../telegram/useBackButton'
import { useMainButton } from '../../telegram/useMainButton'
import type { BarberDetails, BarberService, BookingType } from '../../types'
import { isoDate } from '../../utils/date'
import { formatPrice } from '../../utils/format'
import PlacePicker from './booking/PlacePicker'
import ServicePicker from './booking/ServicePicker'
import SeatCounter from './group/SeatCounter'

export default function GroupBookingPage() {
  const barberId = Number(useParams().id)
  const navigate = useNavigate()
  const [barber, setBarber] = useState<BarberDetails | null>(null)
  const [services, setServices] = useState<BarberService[]>([])
  const [serviceId, setServiceId] = useState<number | null>(null)
  const [title, setTitle] = useState('')
  const [date, setDate] = useState(isoDate(new Date(Date.now() + 86_400_000)))
  const [time, setTime] = useState('07:00')
  const [seats, setSeats] = useState(4)
  const [type, setType] = useState<BookingType>('IN_SHOP')
  const [address, setAddress] = useState('')
  useBackButton()

  useEffect(() => {
    Promise.all([getBarber(barberId), getBarberServices(barberId)])
      .then(([loadedBarber, loadedServices]) => {
        setBarber(loadedBarber)
        setServices(loadedServices)
        setServiceId(loadedServices[0]?.id ?? null)
      })
      .catch(() => undefined)
  }, [barberId])

  const service = services.find((s) => s.id === serviceId)
  const total = (service?.price ?? 0) * seats + (type === 'HOME' ? (barber?.homeServiceExtraPrice ?? 0) : 0)
  const ready = service !== undefined && time !== '' && (type === 'IN_SHOP' || address.trim() !== '')

  const { run: submit, busy } = useAsyncAction(async () => {
    if (!service) return
    const group = await createGroupBooking({
      barberId,
      serviceId: service.id,
      title: title.trim() || undefined,
      date,
      startTime: time,
      seatsCount: seats,
      placeType: type,
      homeAddress: type === 'HOME' ? address.trim() : undefined,
    })
    navigate(`/group/${group.id}`, { replace: true })
  })

  useMainButton(`${seats} ta joyni band qilish`, submit, ready && !busy)

  if (!barber) return <EmptyState text="Yuklanmoqda..." />
  if (services.length === 0) return <EmptyState text="Sartaroshda hali xizmatlar yo'q" />

  return (
    <div className={profileStyles.root}>
      <h1 className={profileStyles.name}>💍 To'y paketi · {barber.displayName}</h1>
      <input
        className={formStyles.input}
        placeholder="Nomi, masalan: Jasurning to'yi"
        maxLength={64}
        value={title}
        onChange={(e) => setTitle(e.target.value)}
      />
      <section className={profileStyles.section}>
        <h2 className={profileStyles.sectionTitle}>Xizmat</h2>
        <ServicePicker services={services} selectedId={serviceId} onSelect={setServiceId} />
      </section>
      <section className={profileStyles.section}>
        <h2 className={profileStyles.sectionTitle}>Kun va boshlanish vaqti</h2>
        <DayPicker value={date} onChange={setDate} />
        <input className={formStyles.input} type="time" step={1800} value={time} onChange={(e) => setTime(e.target.value)} />
      </section>
      <section className={profileStyles.section}>
        <h2 className={profileStyles.sectionTitle}>Odamlar soni</h2>
        <SeatCounter value={seats} onChange={setSeats} />
      </section>
      {barber.homeServiceEnabled && (
        <section className={profileStyles.section}>
          <h2 className={profileStyles.sectionTitle}>Joy</h2>
          <PlacePicker
            type={type}
            extraPrice={barber.homeServiceExtraPrice ?? 0}
            address={address}
            onTypeChange={setType}
            onAddressChange={setAddress}
          />
        </section>
      )}
      <div className={styles.summary}>
        <div className={styles.total}>
          <span>Umumiy narx</span>
          <span>{formatPrice(total)}</span>
        </div>
        <span className={profileStyles.meta}>
          Joylar 30 daqiqa ushlab turiladi. Har kim o'z depozitini to'laydi yoki siz hammasini to'laysiz.
        </span>
      </div>
    </div>
  )
}
