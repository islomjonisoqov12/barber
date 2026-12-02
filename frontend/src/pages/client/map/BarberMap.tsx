import 'leaflet/dist/leaflet.css'
import type { Map as LeafletMap } from 'leaflet'
import { useEffect } from 'react'
import { CircleMarker, MapContainer, Marker, TileLayer, useMap, useMapEvents } from 'react-leaflet'
import { barberIcon } from '../../../components/BarberMarker'
import type { Coordinates } from '../../../hooks/useGeolocation'
import type { SearchArea } from '../../../hooks/useNearbyBarbers'
import styles from '../../../styles/MapPage.module.css'
import MapSizeWatcher from '../../../components/MapSizeWatcher'
import type { NearbyBarber } from '../../../types'

const MIN_RADIUS_KM = 1
const MAX_RADIUS_KM = 50
const ZOOM = 14

interface Props {
  barbers: NearbyBarber[]
  selectedId: number | null
  userLocation: Coordinates | null
  focus: Coordinates
  onSelect: (id: number | null) => void
  onAreaChange: (area: SearchArea) => void
  onLocateMe: () => void
}

export default function BarberMap({ barbers, selectedId, userLocation, focus, onSelect, onAreaChange, onLocateMe }: Props) {
  return (
    <>
      <MapContainer center={[focus.lat, focus.lng]} zoom={ZOOM} zoomControl={false} className={styles.map}>
        <TileLayer url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png" attribution="&copy; OpenStreetMap" />
        <AreaWatcher onAreaChange={onAreaChange} onBackgroundClick={() => onSelect(null)} />
        <FocusController focus={focus} />
        <MapSizeWatcher />
        {userLocation && (
          <CircleMarker
            center={[userLocation.lat, userLocation.lng]}
            radius={8}
            pathOptions={{ color: '#fff', weight: 3, fillColor: '#2481cc', fillOpacity: 1 }}
          />
        )}
        {barbers.map((barber) => (
          <Marker
            key={barber.id}
            position={[barber.lat, barber.lng]}
            icon={barberIcon(barber, barber.id === selectedId)}
            zIndexOffset={barber.id === selectedId ? 1000 : 0}
            eventHandlers={{ click: () => onSelect(barber.id) }}
          />
        ))}
      </MapContainer>
      <button type="button" className={styles.locateButton} onClick={onLocateMe} aria-label="Mening joyim">
        ◎
      </button>
    </>
  )
}

function AreaWatcher({ onAreaChange, onBackgroundClick }: { onAreaChange: Props['onAreaChange']; onBackgroundClick: () => void }) {
  const map = useMapEvents({
    moveend: () => onAreaChange(areaOf(map)),
    click: onBackgroundClick,
  })

  useEffect(() => {
    onAreaChange(areaOf(map))
    // Only on mount: later changes come from moveend
  }, [map])

  return null
}

function FocusController({ focus }: { focus: Coordinates }) {
  const map = useMap()
  useEffect(() => {
    map.setView([focus.lat, focus.lng], Math.max(map.getZoom(), ZOOM))
  }, [map, focus])
  return null
}

// Search radius = distance from the centre to the corner of the visible map
function areaOf(map: LeafletMap): SearchArea {
  const center = map.getCenter()
  const cornerKm = center.distanceTo(map.getBounds().getNorthEast()) / 1000
  return {
    center: { lat: center.lat, lng: center.lng },
    radiusKm: Math.min(MAX_RADIUS_KM, Math.max(MIN_RADIUS_KM, cornerKm)),
  }
}
