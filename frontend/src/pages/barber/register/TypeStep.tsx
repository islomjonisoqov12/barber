import OptionCard from '../../../components/OptionCard'
import styles from '../../../styles/Form.module.css'
import type { BarberType } from '../../../types'

const TYPE_OPTIONS: { type: BarberType; icon: string; title: string; description: string }[] = [
  { type: 'BARBERSHOP', icon: '💈', title: 'Sartaroshxona', description: 'Erkaklar uchun' },
  { type: 'SALON', icon: '💅', title: "Go'zallik saloni", description: 'Ayollar uchun' },
]

export default function TypeStep({ onSelect }: { onSelect: (type: BarberType) => void }) {
  return (
    <>
      <h1 className={styles.title}>Qaysi turdagi joy?</h1>
      {TYPE_OPTIONS.map((option) => (
        <OptionCard
          key={option.type}
          icon={option.icon}
          title={option.title}
          description={option.description}
          onClick={() => onSelect(option.type)}
        />
      ))}
    </>
  )
}
