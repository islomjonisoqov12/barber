import { useNavigate } from 'react-router-dom'
import styles from '../../styles/Form.module.css'
import { useBackButton } from '../../telegram/useBackButton'

const SECTIONS = [
  { path: 'info', label: '👤 Ism, rasm va bio' },
  { path: 'address', label: '📍 Manzil' },
  { path: 'hours', label: '🕘 Ish vaqti va tanaffus' },
  { path: 'home', label: '🏠 Uyga chaqirish' },
  { path: 'deposit', label: '💳 Depozit foizi' },
  { path: 'group', label: "💍 To'y paketi" },
  { path: 'holiday', label: '🌙 Bayram rejimi' },
  { path: 'photos', label: '🖼 Ish namunalari' },
]

export default function SettingsPage() {
  const navigate = useNavigate()
  useBackButton()

  return (
    <div className={styles.root}>
      <h1 className={styles.title}>Sozlamalar</h1>
      <p className={styles.hint}>O'zgarishlar mijozlar ko'radigan profilga darhol ta'sir qiladi.</p>
      {SECTIONS.map((section) => (
        <button
          key={section.path}
          type="button"
          className={styles.secondaryButton}
          onClick={() => navigate(`/settings/${section.path}`)}
        >
          {section.label}
        </button>
      ))}
    </div>
  )
}
