import styles from '../../../styles/Booking.module.css'
import type { BarberService } from '../../../types'
import { formatPrice } from '../../../utils/format'

interface Props {
  services: BarberService[]
  selectedId: number | null
  onSelect: (id: number) => void
}

export default function ServicePicker({ services, selectedId, onSelect }: Props) {
  return (
    <>
      {services.map((service) => (
        <button
          key={service.id}
          type="button"
          className={service.id === selectedId ? styles.optionActive : styles.option}
          onClick={() => onSelect(service.id)}
        >
          <span>{service.name}</span>
          <span className={styles.optionMeta}>
            {formatPrice(service.price)} · {service.durationMinutes} daq
          </span>
        </button>
      ))}
    </>
  )
}
