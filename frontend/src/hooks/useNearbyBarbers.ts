import { useEffect, useState } from 'react'
import { getNearbyBarbers } from '../api/barbers'
import type { Gender, NearbyBarber } from '../types'
import type { Coordinates } from './useGeolocation'

const DEBOUNCE_MS = 500
const TOP_RATING = 4.5

export interface SearchArea {
  center: Coordinates
  radiusKm: number
}

export interface MapFilters {
  homeService: boolean
  openNow: boolean
  topRated: boolean
  shortQueue: boolean
}

// gender is a dependency because the backend picks barbershops or salons from it
export function useNearbyBarbers(area: SearchArea | null, filters: MapFilters, gender: Gender | null) {
  const [barbers, setBarbers] = useState<NearbyBarber[]>([])
  const [loading, setLoading] = useState(false)
  const { homeService, openNow, topRated } = filters

  useEffect(() => {
    if (!area) return
    let cancelled = false
    const timer = setTimeout(() => {
      setLoading(true)
      getNearbyBarbers({
        lat: area.center.lat,
        lng: area.center.lng,
        radiusKm: Math.round(area.radiusKm * 10) / 10,
        homeService: homeService || undefined,
        openNow: openNow || undefined,
        minRating: topRated ? TOP_RATING : undefined,
      })
        .then((list) => !cancelled && setBarbers(list))
        .catch(() => undefined)
        .finally(() => !cancelled && setLoading(false))
    }, DEBOUNCE_MS)
    return () => {
      cancelled = true
      clearTimeout(timer)
    }
  }, [area, homeService, openNow, topRated, gender])

  return { barbers, loading }
}
