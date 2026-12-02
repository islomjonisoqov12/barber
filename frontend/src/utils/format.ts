import type { BarberShort, NearbyBarber } from '../types'

export function formatDistance(km: number): string {
  return km < 1 ? `${Math.round(km * 1000)} m` : `${km.toFixed(1)} km`
}

export function formatRating(barber: BarberShort): string {
  return barber.ratingAvg === null ? 'Yangi' : `⭐ ${barber.ratingAvg.toFixed(1)} (${barber.ratingCount})`
}

export function formatQueue(barber: Pick<NearbyBarber, 'queueCount' | 'waitMinutes'>): string {
  return barber.queueCount === 0
    ? "👥 Navbat yo'q"
    : `👥 Navbat: ${barber.queueCount} kishi · ~${barber.waitMinutes} daq`
}

export function formatPrice(sum: number): string {
  return `${sum.toLocaleString('ru-RU')} so'm`
}
