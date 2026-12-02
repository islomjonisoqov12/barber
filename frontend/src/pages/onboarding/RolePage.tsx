import { useCallback, useState } from 'react'
import { chooseRole } from '../../api/me'
import OptionCard from '../../components/OptionCard'
import styles from '../../styles/Onboarding.module.css'
import { useMainButton } from '../../telegram/useMainButton'
import { confirm } from '../../telegram/webApp'
import type { Role, User } from '../../types'

const ROLE_OPTIONS: { role: Role; icon: string; title: string; description: string }[] = [
  { role: 'CLIENT', icon: '💇', title: 'Mijozman', description: 'Sartarosh topish va bron qilish' },
  {
    role: 'BARBER',
    icon: '✂️',
    title: 'Sartarosh / salon egasiman',
    description: 'Mijoz qabul qilish va navbatni boshqarish',
  },
]

export default function RolePage({ onSaved }: { onSaved: (user: User) => void }) {
  const [selected, setSelected] = useState<Role | null>(null)
  const [saving, setSaving] = useState(false)

  const save = useCallback(async () => {
    const option = ROLE_OPTIONS.find((o) => o.role === selected)
    if (!option || !(await confirm(`"${option.title}" — rolni keyin o'zgartirib bo'lmaydi. Davom etasizmi?`))) {
      return
    }
    setSaving(true)
    try {
      onSaved(await chooseRole(option.role))
    } catch {
      setSaving(false)
    }
  }, [selected, onSaved])

  useMainButton('Davom etish', save, selected !== null && !saving)

  return (
    <div className={styles.root}>
      <h1 className={styles.title}>Siz kimsiz?</h1>
      {ROLE_OPTIONS.map((option) => (
        <OptionCard
          key={option.role}
          icon={option.icon}
          title={option.title}
          description={option.description}
          selected={selected === option.role}
          disabled={saving}
          onClick={() => setSelected(option.role)}
        />
      ))}
      <p className={styles.note}>⚠️ Bitta akkauntga bitta rol. Keyin o'zgartirib bo'lmaydi.</p>
    </div>
  )
}
