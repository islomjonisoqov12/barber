import { useEffect, useState } from 'react'
import { getWorkingHours, saveWorkingHours } from '../../../api/barbers'
import { useAsyncAction } from '../../../hooks/useAsyncAction'
import styles from '../../../styles/Form.module.css'
import { useMainButton } from '../../../telegram/useMainButton'
import type { WorkingDay } from '../../../types'
import WorkingDayRow from './WorkingDayRow'

export default function WorkingHoursEditor({ onSaved }: { onSaved: () => void }) {
  const [week, setWeek] = useState<WorkingDay[]>([])

  useEffect(() => {
    getWorkingHours()
      .then(setWeek)
      .catch(() => undefined)
  }, [])

  const { run: save, busy } = useAsyncAction(async () => {
    await saveWorkingHours(week)
    onSaved()
  })

  useMainButton('Saqlash', save, week.length > 0 && !busy)

  const update = (changed: WorkingDay) =>
    setWeek((days) => days.map((day) => (day.dayOfWeek === changed.dayOfWeek ? changed : day)))

  return (
    <>
      <h1 className={styles.title}>Ish vaqti</h1>
      <p className={styles.hint}>Bo'sh vaqtlar (slotlar) shu jadvaldan hisoblanadi.</p>
      {week.map((day) => (
        <WorkingDayRow key={day.dayOfWeek} day={day} onChange={update} />
      ))}
    </>
  )
}
