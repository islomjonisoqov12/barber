import { useEffect, useRef } from 'react'
import { webApp } from './webApp'

export function useMainButton(text: string, onClick: () => void, enabled = true) {
  const latestOnClick = useRef(onClick)

  useEffect(() => {
    latestOnClick.current = onClick
  })

  useEffect(() => {
    const button = webApp?.MainButton
    if (!button) return
    const handleClick = () => latestOnClick.current()
    button.onClick(handleClick)
    button.show()
    return () => {
      button.offClick(handleClick)
      button.hide()
    }
  }, [])

  useEffect(() => {
    const button = webApp?.MainButton
    if (!button) return
    button.setText(text)
    if (enabled) button.enable()
    else button.disable()
  }, [text, enabled])
}
