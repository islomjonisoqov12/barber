import { useState } from 'react'
import styles from '../styles/Stats.module.css'
import type { DayCount } from '../types'
import { dayLabel } from '../utils/date'

interface Props {
  title: string
  unit: string
  data: DayCount[]
}

// One series, so the title names it and no legend is drawn; tapping a bar shows its exact value
export default function BarChart({ title, unit, data }: Props) {
  const [selected, setSelected] = useState<number | null>(null)
  const max = Math.max(1, ...data.map((d) => d.count))
  const total = data.reduce((sum, d) => sum + d.count, 0)
  const picked = selected === null ? null : data[selected]

  return (
    <section className={styles.chart}>
      <h2 className={styles.chartTitle}>{title}</h2>
      <p className={styles.chartValue}>
        {picked ? `${dayLabel(picked.date)}: ${picked.count} ${unit}` : `Jami: ${total} ${unit}`}
      </p>
      <div className={styles.bars} role="img" aria-label={`${title}: jami ${total} ${unit}`}>
        {data.map((d, i) => (
          <button
            key={d.date}
            type="button"
            className={styles.barSlot}
            title={`${d.date}: ${d.count}`}
            onClick={() => setSelected(i === selected ? null : i)}
          >
            <span className={i === selected ? styles.barActive : styles.bar} style={{ height: `${(d.count / max) * 100}%` }} />
          </button>
        ))}
      </div>
      {data.length > 0 && (
        <div className={styles.axis}>
          <span>{dayLabel(data[0].date)}</span>
          <span>{dayLabel(data[data.length - 1].date)}</span>
        </div>
      )}
    </section>
  )
}
