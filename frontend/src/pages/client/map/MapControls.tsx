import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import type { MapFilters } from '../../../hooks/useNearbyBarbers'
import HolidayBanner from './HolidayBanner'
import styles from '../../../styles/MapPage.module.css'
import type { Gender } from '../../../types'

const FILTER_CHIPS: { key: 'openNow' | 'topRated' | 'shortQueue'; label: string }[] = [
  { key: 'openNow', label: 'Hozir ochiq' },
  { key: 'topRated', label: '⭐ 4.5+' },
  { key: 'shortQueue', label: 'Qisqa navbat' },
]

interface Props {
  gender: Gender | null
  filters: MapFilters
  loading: boolean
  onFiltersChange: (filters: MapFilters) => void
  onToggleGender: () => void
  onSearch: (query: string) => void
  onOpenList: () => void
}

export default function MapControls(props: Props) {
  const { gender, filters, loading, onFiltersChange, onToggleGender, onSearch, onOpenList } = props
  const navigate = useNavigate()
  const [query, setQuery] = useState('')

  return (
    <div className={styles.controls}>
      <HolidayBanner />
      <form
        className={styles.searchRow}
        onSubmit={(e) => {
          e.preventDefault()
          if (query.trim()) onSearch(query.trim())
        }}
      >
        <input
          className={styles.search}
          type="search"
          placeholder={loading ? 'Qidirilmoqda...' : '🔍 Manzil yoki tuman'}
          value={query}
          onChange={(e) => setQuery(e.target.value)}
        />
        <button type="button" className={styles.chip} onClick={onToggleGender}>
          {gender === 'FEMALE' ? '👩 Ayollar' : '👨 Erkaklar'}
        </button>
        <button type="button" className={styles.chip} onClick={onOpenList}>
          ☰ Ro'yxat
        </button>
        <button type="button" className={styles.chip} onClick={() => navigate('/voice')} aria-label="Ovozli bron">
          🎙
        </button>
      </form>
      <div className={styles.tabs}>
        <button
          type="button"
          className={filters.homeService ? styles.tab : styles.tabActive}
          onClick={() => onFiltersChange({ ...filters, homeService: false })}
        >
          Borib oldirish
        </button>
        <button
          type="button"
          className={filters.homeService ? styles.tabActive : styles.tab}
          onClick={() => onFiltersChange({ ...filters, homeService: true })}
        >
          Uyga chaqirish
        </button>
      </div>
      <div className={styles.chips}>
        {FILTER_CHIPS.map(({ key, label }) => (
          <button
            key={key}
            type="button"
            className={filters[key] ? styles.chipActive : styles.chip}
            onClick={() => onFiltersChange({ ...filters, [key]: !filters[key] })}
          >
            {label}
          </button>
        ))}
      </div>
    </div>
  )
}
