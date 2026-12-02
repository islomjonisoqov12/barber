import { useMemo, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import BarberCard from '../../../components/BarberCard'
import EmptyState from '../../../components/EmptyState'
import mapStyles from '../../../styles/MapPage.module.css'
import type { NearbyBarber } from '../../../types'

type Sort = 'distance' | 'rating' | 'queue'

const SORTS: { key: Sort; label: string }[] = [
  { key: 'distance', label: 'Eng yaqin' },
  { key: 'rating', label: 'Reyting' },
  { key: 'queue', label: 'Qisqa navbat' },
]

const COMPARATORS: Record<Sort, (a: NearbyBarber, b: NearbyBarber) => number> = {
  distance: (a, b) => a.distanceKm - b.distanceKm,
  rating: (a, b) => (b.ratingAvg ?? 0) - (a.ratingAvg ?? 0),
  queue: (a, b) => a.queueCount - b.queueCount,
}

export default function BarberList({ barbers }: { barbers: NearbyBarber[] }) {
  const navigate = useNavigate()
  const [sort, setSort] = useState<Sort>('distance')
  const sorted = useMemo(() => [...barbers].sort(COMPARATORS[sort]), [barbers, sort])

  return (
    <div className={mapStyles.listPage}>
      <div className={mapStyles.chips}>
        {SORTS.map(({ key, label }) => (
          <button
            key={key}
            type="button"
            className={sort === key ? mapStyles.chipActive : mapStyles.chip}
            onClick={() => setSort(key)}
          >
            {label}
          </button>
        ))}
      </div>
      {sorted.length === 0 && <EmptyState text="Bu hududda sartarosh topilmadi" />}
      {sorted.map((barber) => (
        <BarberCard key={barber.id} barber={barber} onClick={() => navigate(`/barbers/${barber.id}`)} />
      ))}
    </div>
  )
}
