import formStyles from '../../../styles/Form.module.css'

const MIN = 2
const MAX = 12

export default function SeatCounter({ value, onChange }: { value: number; onChange: (value: number) => void }) {
  return (
    <div className={formStyles.row}>
      <button type="button" className={formStyles.secondaryButton} disabled={value <= MIN} onClick={() => onChange(value - 1)}>
        −
      </button>
      <strong>{value} kishi</strong>
      <button type="button" className={formStyles.secondaryButton} disabled={value >= MAX} onClick={() => onChange(value + 1)}>
        +
      </button>
    </div>
  )
}
