import { useState } from 'react'
import { addService } from '../../../api/barbers'
import { useAsyncAction } from '../../../hooks/useAsyncAction'
import styles from '../../../styles/Form.module.css'
import type { BarberService } from '../../../types'

const EMPTY_FORM = { name: '', price: '', durationMinutes: '30' }

export default function ServiceAddForm({ onAdded }: { onAdded: (service: BarberService) => void }) {
  const [form, setForm] = useState(EMPTY_FORM)

  const { run: add, busy } = useAsyncAction(async () => {
    onAdded(
      await addService({
        name: form.name.trim(),
        price: Number(form.price),
        durationMinutes: Number(form.durationMinutes),
      }),
    )
    setForm(EMPTY_FORM)
  })

  const canAdd = form.name.trim() !== '' && form.price !== '' && form.durationMinutes !== '' && !busy

  return (
    <>
      <input
        className={styles.input}
        placeholder="Xizmat nomi (masalan, Soch olish)"
        maxLength={64}
        value={form.name}
        onChange={(e) => setForm({ ...form, name: e.target.value })}
      />
      <div className={styles.row}>
        <input
          className={styles.input}
          type="number"
          inputMode="numeric"
          placeholder="Narx, so'm"
          value={form.price}
          onChange={(e) => setForm({ ...form, price: e.target.value })}
        />
        <input
          className={styles.input}
          type="number"
          inputMode="numeric"
          placeholder="Daqiqa"
          value={form.durationMinutes}
          onChange={(e) => setForm({ ...form, durationMinutes: e.target.value })}
        />
      </div>
      <button type="button" className={styles.secondaryButton} disabled={!canAdd} onClick={add}>
        + Yangi xizmat qo'shish
      </button>
    </>
  )
}
