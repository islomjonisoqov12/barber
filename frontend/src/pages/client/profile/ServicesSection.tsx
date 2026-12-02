import styles from '../../../styles/Profile.module.css'
import type { BarberService } from '../../../types'
import { formatPrice } from '../../../utils/format'

export default function ServicesSection({ services }: { services: BarberService[] }) {
  if (services.length === 0) return null
  return (
    <section className={styles.section}>
      <h2 className={styles.sectionTitle}>Xizmatlar va narxlar</h2>
      {services.map((service) => (
        <div key={service.id} className={styles.serviceRow}>
          <span>{service.name}</span>
          <span className={styles.serviceMeta}>
            {formatPrice(service.price)} · {service.durationMinutes} daq
          </span>
        </div>
      ))}
    </section>
  )
}
