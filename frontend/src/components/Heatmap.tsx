import { useState } from 'react'
import styles from '../styles/Stats.module.css'
import type { BarberStats } from '../types'

const DAYS = ['Du', 'Se', 'Cho', 'Pay', 'Ju', 'Sha', 'Ya']
const FIRST_HOUR = 8
const LAST_HOUR = 21

// Single hue: cell opacity grows with the number of visits in that weekday and hour
export default function Heatmap({ cells }: { cells: BarberStats['heatmap'] }) {
  const [picked, setPicked] = useState<string | null>(null)
  const hours = Array.from({ length: LAST_HOUR - FIRST_HOUR + 1 }, (_, i) => FIRST_HOUR + i)
  const counts = new Map(cells.map((c) => [`${c.dayOfWeek}-${c.hour}`, c.count]))
  const max = Math.max(1, ...cells.map((c) => c.count))

  return (
    <section className={styles.chart}>
      <h2 className={styles.chartTitle}>Eng band soatlar</h2>
      <p className={styles.chartValue}>{picked ?? 'Katakni bosing — mijozlar soni chiqadi'}</p>
      <div className={styles.heatmap} style={{ gridTemplateColumns: `28px repeat(${hours.length}, 1fr)` }}>
        <span />
        {hours.map((hour) => (
          <span key={hour}>{hour % 3 === 0 ? hour : ''}</span>
        ))}
        {DAYS.map((day, index) => (
          <HeatRow key={day} day={day} dayOfWeek={index + 1} hours={hours} counts={counts} max={max} onPick={setPicked} />
        ))}
      </div>
    </section>
  )
}

interface RowProps {
  day: string
  dayOfWeek: number
  hours: number[]
  counts: Map<string, number>
  max: number
  onPick: (text: string) => void
}

function HeatRow({ day, dayOfWeek, hours, counts, max, onPick }: RowProps) {
  return (
    <>
      <span className={styles.rowLabel}>{day}</span>
      {hours.map((hour) => {
        const count = counts.get(`${dayOfWeek}-${hour}`) ?? 0
        const label = `${day} ${hour}:00 — ${count} mijoz`
        return (
          <button
            key={hour}
            type="button"
            className={count === 0 ? styles.cellEmpty : styles.cell}
            style={count === 0 ? undefined : { opacity: 0.25 + (0.75 * count) / max }}
            title={label}
            aria-label={label}
            onClick={() => onPick(label)}
          />
        )
      })}
    </>
  )
}
