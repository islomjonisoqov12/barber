import { useEffect, useState } from 'react'
import { getMyServices } from '../../api/barbers'
import styles from '../../styles/Form.module.css'
import { useBackButton } from '../../telegram/useBackButton'
import type { BarberService } from '../../types'
import ServiceAddForm from './services/ServiceAddForm'
import ServiceRow from './services/ServiceRow'

export default function ServicesPage() {
  const [services, setServices] = useState<BarberService[]>([])
  useBackButton()

  useEffect(() => {
    getMyServices()
      .then(setServices)
      .catch(() => undefined)
  }, [])

  const replace = (changed: BarberService) =>
    setServices((list) => list.map((s) => (s.id === changed.id ? changed : s)))

  return (
    <div className={styles.root}>
      <h1 className={styles.title}>Xizmatlarim</h1>
      <p className={styles.hint}>
        Narxni bosib o'zgartiring. Yangi narx faqat yangi bronlarga ta'sir qiladi. 🙈 — mijozlardan yashirilgan.
      </p>
      <ul className={styles.list}>
        {services.map((service) => (
          <ServiceRow
            key={service.id}
            service={service}
            onChange={replace}
            onDeleted={(id) => setServices((list) => list.filter((s) => s.id !== id))}
          />
        ))}
      </ul>
      <ServiceAddForm onAdded={(service) => setServices((list) => [...list, service])} />
    </div>
  )
}
