import { useState } from 'react'
import { deleteService, setServiceActive, updateService } from '../../../api/barbers'
import { useAsyncAction } from '../../../hooks/useAsyncAction'
import styles from '../../../styles/Form.module.css'
import { confirm } from '../../../telegram/webApp'
import type { BarberService } from '../../../types'
import { formatPrice } from '../../../utils/format'

interface Props {
  service: BarberService
  onChange: (service: BarberService) => void
  onDeleted: (id: number) => void
}

export default function ServiceRow({ service, onChange, onDeleted }: Props) {
  const [price, setPrice] = useState<string | null>(null)

  const { run: savePrice, busy: saving } = useAsyncAction(async () => {
    const { name, durationMinutes, active } = service
    onChange(await updateService(service.id, { name, durationMinutes, price: Number(price), active }))
    setPrice(null)
  })

  const { run: toggle, busy: toggling } = useAsyncAction(async () =>
    onChange(await setServiceActive(service.id, !service.active)),
  )

  const { run: remove } = useAsyncAction(async () => {
    if (!(await confirm(`«${service.name}» xizmatini o'chirasizmi? Eski bronlar saqlanib qoladi.`))) return
    await deleteService(service.id)
    onDeleted(service.id)
  })

  return (
    <li className={service.active ? styles.listItem : `${styles.listItem} ${styles.muted}`}>
      <span>
        {service.name} · {service.durationMinutes} daq
        <br />
        {price === null ? (
          <button type="button" className={styles.remove} onClick={() => setPrice(String(service.price))}>
            ✏️ {formatPrice(service.price)}
          </button>
        ) : (
          <span className={styles.row}>
            <input
              className={styles.input}
              type="number"
              inputMode="numeric"
              autoFocus
              value={price}
              onChange={(e) => setPrice(e.target.value)}
            />
            <button type="button" className={styles.remove} disabled={saving || price === ''} onClick={savePrice}>
              ✓
            </button>
          </span>
        )}
      </span>
      <span className={styles.row}>
        <button type="button" className={styles.remove} disabled={toggling} onClick={toggle}>
          {service.active ? '👁' : '🙈'}
        </button>
        <button type="button" className={styles.remove} onClick={remove} aria-label="O'chirish">
          ✕
        </button>
      </span>
    </li>
  )
}
