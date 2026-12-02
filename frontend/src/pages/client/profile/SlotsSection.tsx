import { useState } from 'react'
import DayPicker from '../../../components/DayPicker'
import TimeSlotGrid from '../../../components/TimeSlotGrid'
import { useSlots } from '../../../hooks/useSlots'
import styles from '../../../styles/Profile.module.css'
import { isoDate } from '../../../utils/date'

interface Props {
  barberId: number
  onPick?: (date: string, time: string) => void
}

export default function SlotsSection({ barberId, onPick }: Props) {
  const [date, setDate] = useState(isoDate)
  const slots = useSlots(barberId, date)

  return (
    <section className={styles.section}>
      <h2 className={styles.sectionTitle}>Bo'sh vaqtlar</h2>
      <DayPicker value={date} onChange={setDate} />
      <TimeSlotGrid slots={slots} onSelect={(time) => onPick?.(date, time)} />
    </section>
  )
}
