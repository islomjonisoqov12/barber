import { useCallback, useState } from 'react'
import { webApp } from '../telegram/webApp'

export interface Coordinates {
  lat: number
  lng: number
}

const LAST_LOCATION_KEY = 'barber.lastLocation'

export function loadLastLocation(): Coordinates | null {
  try {
    const saved = JSON.parse(localStorage.getItem(LAST_LOCATION_KEY) ?? 'null') as Coordinates | null
    return saved && typeof saved.lat === 'number' && typeof saved.lng === 'number' ? saved : null
  } catch {
    return null
  }
}

export function saveLastLocation(location: Coordinates) {
  localStorage.setItem(LAST_LOCATION_KEY, JSON.stringify(location))
}

export function useGeolocation() {
  const [locating, setLocating] = useState(false)

  const locate = useCallback(async () => {
    setLocating(true)
    try {
      return await getLocation()
    } finally {
      setLocating(false)
    }
  }, [])

  return { locate, locating }
}

const LOCATE_TIMEOUT_MS = 15000

// True when the user refused location access to the bot: only Telegram's settings screen can undo that
export function locationDenied(): boolean {
  const manager = webApp?.LocationManager
  return Boolean(manager?.isInited && manager.isAccessRequested && !manager.isAccessGranted)
}

export function openLocationSettings() {
  webApp?.LocationManager?.openSettings()
}

// A dropped callback must not leave the button spinning forever
function getLocation(): Promise<Coordinates | null> {
  const timeout = new Promise<null>((resolve) => setTimeout(() => resolve(null), LOCATE_TIMEOUT_MS))
  return Promise.race([fromTelegram(), timeout])
}

// Telegram's LocationManager (Bot API 8.0+) first, the browser API as a fallback.
// init() never calls its callback when the manager is already initialised (e.g. by the map page),
// so it is only called once.
function fromTelegram(): Promise<Coordinates | null> {
  const manager = webApp?.LocationManager
  if (!manager || !webApp?.isVersionAtLeast('8.0')) return fromBrowser()
  return new Promise((resolve) => {
    const request = () => {
      if (!manager.isLocationAvailable) {
        resolve(fromBrowser())
        return
      }
      manager.getLocation((location) =>
        resolve(location && { lat: location.latitude, lng: location.longitude }),
      )
    }
    if (manager.isInited) request()
    else manager.init(request)
  })
}

function fromBrowser(): Promise<Coordinates | null> {
  return new Promise((resolve) => {
    if (!navigator.geolocation) {
      resolve(null)
      return
    }
    navigator.geolocation.getCurrentPosition(
      (position) => resolve({ lat: position.coords.latitude, lng: position.coords.longitude }),
      () => resolve(null),
      { enableHighAccuracy: true, timeout: 10000 },
    )
  })
}
