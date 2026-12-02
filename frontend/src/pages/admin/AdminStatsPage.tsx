import { useEffect, useState } from 'react'
import { getAdminStats } from '../../api/stats'
import BarChart from '../../components/BarChart'
import EmptyState from '../../components/EmptyState'
import PeriodPicker from '../../components/PeriodPicker'
import StatTiles from '../../components/StatTiles'
import styles from '../../styles/Stats.module.css'
import type { AdminStats } from '../../types'
import { lastDays } from '../../utils/date'
import BookingsTable from './BookingsTable'
import HolidaysCard from './HolidaysCard'
import PredictionCard from './PredictionCard'

export default function AdminStatsPage() {
  const [days, setDays] = useState(30)
  const [stats, setStats] = useState<AdminStats | null>(null)

  useEffect(() => {
    getAdminStats(...lastDays(days))
      .then(setStats)
      .catch(() => undefined)
  }, [days])

  if (!stats) return <EmptyState text="Yuklanmoqda..." />

  return (
    <div className={styles.root}>
      <StatTiles
        tiles={[
          { label: 'Foydalanuvchilar', value: stats.users },
          { label: 'Mijozlar', value: stats.clients },
          { label: 'Sartaroshlar', value: stats.barbers },
          { label: "To'langan bronlar", value: stats.bookings },
        ]}
      />
      <PeriodPicker days={days} onChange={setDays} />
      <BarChart title="Kunlik bronlar" unit="bron" data={stats.daily} />
      <BookingsTable />
      <PredictionCard />
      <HolidaysCard />
    </div>
  )
}
