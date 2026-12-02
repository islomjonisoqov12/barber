import { useEffect, useState } from 'react'
import { deleteService, getMyServices } from '../../../api/barbers'
import styles from '../../../styles/Form.module.css'
import { useMainButton } from '../../../telegram/useMainButton'
import type { BarberService } from '../../../types'
import ServiceAddForm from '../services/ServiceAddForm'

export default function ServicesStep({ onNext }: { onNext: () => void }) {
  const [services, setServices] = useState<BarberService[]>([])

  useEffect(() => {
    getMyServices()
      .then(setServices)
      .catch(() => undefined)
  }, [])

  const remove = async (id: number) => {
    await deleteService(id)
    setServices((list) => list.filter((s) => s.id !== id))
  }

  useMainButton('Davom etish', onNext, services.length > 0)

  return (
    <>
      <h1 className={styles.title}>Xizmatlar va narxlar</h1>
      {services.length === 0 && <p className={styles.hint}>Kamida bitta xizmat qo'shing.</p>}
      <ul className={styles.list}>
        {services.map((service) => (
          <li key={service.id} className={styles.listItem}>
            <span>
              {service.name} · {service.price.toLocaleString('ru-RU')} so'm · {service.durationMinutes} daq
            </span>
            <button type="button" className={styles.remove} onClick={() => remove(service.id).catch(() => undefined)}>
              ✕
            </button>
          </li>
        ))}
      </ul>
      <ServiceAddForm onAdded={(service) => setServices((list) => [...list, service])} />
    </>
  )
}
