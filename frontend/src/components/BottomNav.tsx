import { useLocation, useNavigate } from 'react-router-dom'
import styles from '../styles/BottomNav.module.css'

const TABS = [
  { path: '/', label: '🗺 Xarita' },
  { path: '/bookings', label: '📅 Bronlarim' },
  { path: '/follows', label: '⭐ Obunalarim' },
]

// Client main sections; hidden on inner pages, where Telegram's BackButton leads back
export default function BottomNav() {
  const { pathname } = useLocation()
  const navigate = useNavigate()

  if (!TABS.some((tab) => tab.path === pathname)) return null
  return (
    <>
      <div className={styles.spacer} />
      <nav className={styles.nav}>
        {TABS.map((tab) => (
          <button
            key={tab.path}
            type="button"
            className={tab.path === pathname ? styles.tabActive : styles.tab}
            onClick={() => navigate(tab.path, { replace: true })}
          >
            {tab.label}
          </button>
        ))}
      </nav>
    </>
  )
}
