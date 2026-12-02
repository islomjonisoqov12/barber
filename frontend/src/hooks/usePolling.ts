import { useEffect, useRef } from 'react'

export function usePolling(callback: () => Promise<unknown>, intervalMs: number, enabled = true) {
  const latestCallback = useRef(callback)

  useEffect(() => {
    latestCallback.current = callback
  })

  useEffect(() => {
    if (!enabled) return
    const id = setInterval(() => latestCallback.current().catch(() => undefined), intervalMs)
    return () => clearInterval(id)
  }, [intervalMs, enabled])
}
