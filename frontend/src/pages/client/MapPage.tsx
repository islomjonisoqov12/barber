import { useCallback, useEffect, useMemo, useState } from 'react'
import { updateGender } from '../../api/me'
import { searchPlace } from '../../api/geocoding'
import { type Coordinates, loadLastLocation, saveLastLocation, useGeolocation } from '../../hooks/useGeolocation'
import { type MapFilters, type SearchArea, useNearbyBarbers } from '../../hooks/useNearbyBarbers'
import styles from '../../styles/MapPage.module.css'
import { useBackButton } from '../../telegram/useBackButton'
import { webApp } from '../../telegram/webApp'
import type { User } from '../../types'
import BarberList from './map/BarberList'
import BarberMap from './map/BarberMap'
import BarberSheet from './map/BarberSheet'
import LocationGate from './map/LocationGate'
import MapControls from './map/MapControls'

const TASHKENT: Coordinates = { lat: 41.3111, lng: 69.2797 }
const SHORT_QUEUE_MAX = 2
const NO_FILTERS: MapFilters = { homeService: false, openNow: false, topRated: false, shortQueue: false }

export default function MapPage({ user, onUserChange }: { user: User; onUserChange: (user: User) => void }) {
  const [userLocation, setUserLocation] = useState(loadLastLocation)
  const [gatePassed, setGatePassed] = useState(() => loadLastLocation() !== null)
  const [focus, setFocus] = useState<Coordinates>(() => loadLastLocation() ?? TASHKENT)
  const [area, setArea] = useState<SearchArea | null>(null)
  const [filters, setFilters] = useState(NO_FILTERS)
  const [selectedId, setSelectedId] = useState<number | null>(null)
  const [listOpen, setListOpen] = useState(false)
  const { locate } = useGeolocation()
  const { barbers, loading } = useNearbyBarbers(area, filters, user.gender)

  const visible = useMemo(
    () => (filters.shortQueue ? barbers.filter((b) => b.queueCount <= SHORT_QUEUE_MAX) : barbers),
    [barbers, filters.shortQueue],
  )
  const selected = visible.find((b) => b.id === selectedId) ?? null

  const closeList = useCallback(() => setListOpen(false), [])
  const closeSheet = useCallback(() => setSelectedId(null), [])
  useBackButton(listOpen ? closeList : closeSheet, listOpen || selected !== null)

  useEffect(() => {
    // Otherwise dragging the map down closes the Mini App
    webApp?.disableVerticalSwipes?.()
    return () => webApp?.enableVerticalSwipes?.()
  }, [])

  const applyLocation = (location: Coordinates) => {
    setUserLocation(location)
    saveLastLocation(location)
    setFocus(location)
  }

  const locateMe = async () => {
    const location = await locate()
    if (location) applyLocation(location)
    else webApp?.showAlert("Joylashuvni aniqlab bo'lmadi")
  }

  const search = async (query: string) => {
    const place = await searchPlace(query)
    if (place) setFocus(place)
    else webApp?.showAlert('Manzil topilmadi')
  }

  const toggleGender = () =>
    updateGender(user.gender === 'FEMALE' ? 'MALE' : 'FEMALE')
      .then(onUserChange)
      .catch(() => undefined)

  if (!gatePassed) {
    return (
      <LocationGate
        onDone={(location) => {
          if (location) applyLocation(location)
          setGatePassed(true)
        }}
      />
    )
  }

  return (
    <div className={styles.page}>
      <BarberMap
        barbers={visible}
        selectedId={selectedId}
        userLocation={userLocation}
        focus={focus}
        onSelect={setSelectedId}
        onAreaChange={setArea}
        onLocateMe={locateMe}
      />
      <MapControls
        gender={user.gender}
        filters={filters}
        loading={loading}
        onFiltersChange={setFilters}
        onToggleGender={toggleGender}
        onSearch={search}
        onOpenList={() => {
          setSelectedId(null)
          setListOpen(true)
        }}
      />
      {selected && <BarberSheet barber={selected} onClose={closeSheet} />}
      {listOpen && <BarberList barbers={visible} />}
    </div>
  )
}
