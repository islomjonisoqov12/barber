import type { Coordinates } from '../hooks/useGeolocation'

const EARTH_RADIUS_KM = 6371
const CITY_SPEED_KMH = 25

export function distanceKm(a: Coordinates, b: Coordinates): number {
  const rad = (deg: number) => (deg * Math.PI) / 180
  const dLat = rad(b.lat - a.lat)
  const dLng = rad(b.lng - a.lng)
  const h = Math.sin(dLat / 2) ** 2 + Math.cos(rad(a.lat)) * Math.cos(rad(b.lat)) * Math.sin(dLng / 2) ** 2
  return 2 * EARTH_RADIUS_KM * Math.asin(Math.sqrt(h))
}

/** Driving time across the city */
export function travelMinutes(km: number): number {
  return Math.ceil((km / CITY_SPEED_KMH) * 60)
}
