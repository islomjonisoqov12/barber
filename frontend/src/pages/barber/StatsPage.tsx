import { useEffect, useState } from 'react'
import { getBarberStats } from '../../api/stats'
import BarChart from '../../components/BarChart'
import EmptyState from '../../components/EmptyState'
import Heatmap from '../../components/Heatmap'
import PeriodPicker from '../../components/PeriodPicker'
import StatTiles from '../../components/StatTiles'
import styles from '../../styles/Stats.module.css'
import { useBackButton } from '../../telegram/useBackButton'
import type { BarberStats } from '../../types'
import { lastDays } from '../../utils/date'
import { formatPrice } from '../../utils/format'
import HolidayInsightCard from './stats/HolidayInsightCard'
import QuietHours from './stats/QuietHours'

export default function StatsPage() {
  const [days, setDays] = useState(30)
  const [stats, setStats] = useState<BarberStats | null>(null)
  useBackButton()

  useEffect(() => {
    getBarberStats(...lastDays(days))
      .then(setStats)
      .catch(() => undefined)
  }, [days])

  if (!stats) return <EmptyState text="Yuklanmoqda..." />

  return (
    <div className={styles.root}>
      <PeriodPicker days={days} onChange={setDays} />
      <StatTiles
        tiles={[
          { label: 'Bronlar', value: stats.bookings },
          { label: 'Daromad', value: formatPrice(stats.revenue) },
          { label: 'Bekor qilingan', value: stats.cancelled },
          { label: 'Kelmaganlar (NO_SHOW)', value: stats.noShow },
          { label: 'Ilovasiz mijozlar', value: stats.walkIns },
          { label: `Reyting (${stats.ratingCount})`, value: stats.ratingAvg?.toFixed(1) ?? '—' },
        ]}
      />
      <BarChart title="Kunlik bronlar" unit="bron" data={stats.daily} />
      <Heatmap cells={stats.heatmap} />
      <BarChart title={`Yangi obunachilar (jami ${stats.followers})`} unit="obunachi" data={stats.followersDaily} />
      <QuietHours hours={stats.quietHours} />
      <HolidayInsightCard insight={stats.holidayInsight} />
    </div>
  )
}
