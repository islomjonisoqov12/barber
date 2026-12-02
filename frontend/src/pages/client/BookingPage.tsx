import { useEffect, useState } from 'react'
import { useNavigate, useParams, useSearchParams } from 'react-router-dom'
import { getBarber, getBarberServices } from '../../api/barbers'
import { createBooking } from '../../api/bookings'
import DayPicker from '../../components/DayPicker'
import EmptyState from '../../components/EmptyState'
import TimeSlotGrid from '../../components/TimeSlotGrid'
import { useAsyncAction } from '../../hooks/useAsyncAction'
import { loadLastLocation } from '../../hooks/useGeolocation'
import { useSlots } from '../../hooks/useSlots'
import styles from '../../styles/Booking.module.css'
import profileStyles from '../../styles/Profile.module.css'
import { useBackButton } from '../../telegram/useBackButton'
import { useMainButton } from '../../telegram/useMainButton'
import type { BarberDetails, BarberService, BookingType } from '../../types'
import { isoDate, toInstant } from '../../utils/date'
import { formatPrice } from '../../utils/format'
import PlacePicker from './booking/PlacePicker'
import ServicePicker from './booking/ServicePicker'

export default function BookingPage() {
  const barberId = Number(useParams().id)
  const [params] = useSearchParams()
  const navigate = useNavigate()
  const [barber, setBarber] = useState<BarberDetails | null>(null)
  const [services, setServices] = useState<BarberService[]>([])
  const [serviceId, setServiceId] = useState<number | null>(null)
  const [date, setDate] = useState(params.get('date') ?? isoDate())
  const [time, setTime] = useState(params.get('time'))
  const [type, setType] = useState<BookingType>('IN_SHOP')
  const [address, setAddress] = useState('')
  const slots = useSlots(barberId, date, serviceId ?? undefined)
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
  const extra = type === 'HOME' ? (barber?.homeServiceExtraPrice ?? 0) : 0
  const total = (service?.price ?? 0) + extra
  const deposit = Math.floor((total * (barber?.depositPercent ?? 50)) / 100)
  // A time preselected on the map may not fit the chosen service, so only a free slot counts
  const timeIsFree = slots?.some((slot) => slot.time === time && slot.status === 'FREE') ?? false
  const ready = service !== undefined && timeIsFree && (type === 'IN_SHOP' || address.trim() !== '')

  const { run: submit, busy } = useAsyncAction(async () => {
    if (!service || !time) return
    const home = type === 'HOME' ? loadLastLocation() : null
    const booking = await createBooking({
      barberId,
      serviceId: service.id,
      startTime: toInstant(date, time),
      type,
      homeAddress: type === 'HOME' ? address.trim() : undefined,
      homeLat: home?.lat,
      homeLng: home?.lng,
    })
    navigate(`/pay/${booking.id}`, { replace: true })
  })

  useMainButton(`To'lovga o'tish · ${formatPrice(deposit)}`, submit, ready && !busy)

  const changeDate = (newDate: string) => {
    setDate(newDate)
    setTime(null)
  }

  if (!barber) return <EmptyState text="Yuklanmoqda..." />
  if (services.length === 0) return <EmptyState text="Sartaroshda hali xizmatlar yo'q" />

  return (
    <div className={profileStyles.root}>
      <h1 className={profileStyles.name}>{barber.displayName}</h1>
      <section className={profileStyles.section}>
        <h2 className={profileStyles.sectionTitle}>Xizmat</h2>
        <ServicePicker services={services} selectedId={serviceId} onSelect={setServiceId} />
      </section>
      <section className={profileStyles.section}>
        <h2 className={profileStyles.sectionTitle}>Sana va vaqt</h2>
        <DayPicker value={date} onChange={changeDate} />
        <TimeSlotGrid slots={slots} selected={timeIsFree ? time : null} onSelect={setTime} />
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
        <div className={styles.summaryRow}>
          <span>Jami narx</span>
          <span>{formatPrice(total)}</span>
        </div>
        <div className={styles.total}>
          <span>To'lov ({barber.depositPercent}%)</span>
          <span>{formatPrice(deposit)}</span>
        </div>
        <span className={profileStyles.meta}>Qolgan summa joyida to'lanadi</span>
      </div>
    </div>
  )
}
