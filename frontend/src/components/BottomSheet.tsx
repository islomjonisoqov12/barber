import { useRef, type ReactNode } from 'react'
import styles from '../styles/BottomSheet.module.css'

const SWIPE_PX = 60

interface Props {
  children: ReactNode
  onClose: () => void
  onExpand?: () => void
}

export default function BottomSheet({ children, onClose, onExpand }: Props) {
  const startY = useRef<number | null>(null)

  const handleTouchEnd = (endY: number) => {
    if (startY.current === null) return
    const delta = endY - startY.current
    startY.current = null
    if (delta > SWIPE_PX) onClose()
    else if (delta < -SWIPE_PX) onExpand?.()
  }

  return (
    <div
      className={styles.sheet}
      onTouchStart={(e) => (startY.current = e.touches[0].clientY)}
      onTouchEnd={(e) => handleTouchEnd(e.changedTouches[0].clientY)}
    >
      <div className={styles.handle} />
      {children}
    </div>
  )
}
