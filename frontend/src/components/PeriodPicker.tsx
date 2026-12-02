import mapStyles from '../styles/MapPage.module.css'

const PERIODS = [7, 30, 90]

export default function PeriodPicker({ days, onChange }: { days: number; onChange: (days: number) => void }) {
  return (
    <div className={mapStyles.tabs}>
      {PERIODS.map((period) => (
        <button
          key={period}
          type="button"
          className={period === days ? mapStyles.tabActive : mapStyles.tab}
          onClick={() => onChange(period)}
        >
          {period} kun
        </button>
      ))}
    </div>
  )
}
