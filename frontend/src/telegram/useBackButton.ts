import { useEffect } from 'react'
import { useNavigate } from 'react-router-dom'
import { webApp } from './webApp'

export function useBackButton(onBack?: () => void, visible = true) {
  const navigate = useNavigate()

  useEffect(() => {
    const button = webApp?.BackButton
    if (!button || !visible) return
    const handleClick = onBack ?? (() => navigate(-1))
    button.onClick(handleClick)
    button.show()
    return () => {
      button.offClick(handleClick)
      button.hide()
    }
  }, [navigate, onBack, visible])
}
