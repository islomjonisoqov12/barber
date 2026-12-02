import { useState } from 'react'
import { updateGender } from '../../api/me'
import OptionCard from '../../components/OptionCard'
import styles from '../../styles/Onboarding.module.css'
import type { Gender, User } from '../../types'

const GENDER_OPTIONS: { gender: Gender; icon: string; title: string; description: string }[] = [
  { gender: 'MALE', icon: '👨', title: 'Erkak', description: 'Sartaroshxonalar' },
  { gender: 'FEMALE', icon: '👩', title: 'Ayol', description: "Go'zallik salonlari" },
]

export default function GenderPage({ onSaved }: { onSaved: (user: User) => void }) {
  const [saving, setSaving] = useState(false)

  const choose = async (gender: Gender) => {
    setSaving(true)
    try {
      onSaved(await updateGender(gender))
    } catch {
      setSaving(false)
    }
  }

  return (
    <div className={styles.root}>
      <h1 className={styles.title}>Kim uchun xizmat qidiryapsiz?</h1>
      {GENDER_OPTIONS.map((option) => (
        <OptionCard
          key={option.gender}
          icon={option.icon}
          title={option.title}
          description={option.description}
          disabled={saving}
          onClick={() => choose(option.gender)}
        />
      ))}
      <p className={styles.note}>Buni keyin sozlamalarda o'zgartirish mumkin.</p>
    </div>
  )
}
