import 'leaflet/dist/leaflet.css'
import { useEffect } from 'react'
import { CircleMarker, MapContainer, TileLayer, useMap, useMapEvents } from 'react-leaflet'
import { loadLastLocation } from '../hooks/useGeolocation'
import styles from '../styles/LocationPicker.module.css'
import { webApp } from '../telegram/webApp'
import MapSizeWatcher from './MapSizeWatcher'

const TASHKENT: [number, number] = [41.3111, 69.2797]

interface Props {
  lat: number | null
  lng: number | null
  onChange: (lat: number, lng: number) => void
}

export default function LocationPicker({ lat, lng, onChange }: Props) {
  const position: [number, number] | null = lat !== null && lng !== null ? [lat, lng] : null

  useEffect(() => {
    // Otherwise dragging the map down collapses the Mini App instead of moving the map
    webApp?.disableVerticalSwipes?.()
    return () => webApp?.enableVerticalSwipes?.()
  }, [])

  return (
    <MapContainer center={position ?? startPoint()} zoom={15} className={styles.map}>
      <TileLayer
        url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
        attribution="&copy; OpenStreetMap"
      />
      <MapSizeWatcher />
      <ClickToPick onChange={onChange} />
      {position && (
        <>
          <CircleMarker center={position} radius={10} pathOptions={{ color: '#e53935', fillOpacity: 0.9 }} />
          <FollowPin lat={position[0]} lng={position[1]} />
        </>
      )}
    </MapContainer>
  )
}

// Where the user last was on the client map, so an Urgench barber does not start in Tashkent
function startPoint(): [number, number] {
  const last = loadLastLocation()
  return last ? [last.lat, last.lng] : TASHKENT
}

function ClickToPick({ onChange }: { onChange: Props['onChange'] }) {
  useMapEvents({ click: (event) => onChange(event.latlng.lat, event.latlng.lng) })
  return null
}

function FollowPin({ lat, lng }: { lat: number; lng: number }) {
  const map = useMap()
  useEffect(() => {
    map.panTo([lat, lng])
  }, [map, lat, lng])
  return null
}
