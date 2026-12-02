import { useEffect, useState } from 'react'
import { getSlots } from '../api/barbers'
import type { Slot } from '../types'

// null while loading
export function useSlots(barberId: number, date: string, serviceId?: number) {
  const [slots, setSlots] = useState<Slot[] | null>(null)

  useEffect(() => {
    let cancelled = false
    setSlots(null)
    getSlots(barberId, date, serviceId)
      .then((list) => !cancelled && setSlots(list))
      .catch(() => !cancelled && setSlots([]))
    return () => {
      cancelled = true
    }
  }, [barberId, date, serviceId])

  return slots
}
