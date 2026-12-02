import { divIcon } from 'leaflet'
import { renderToStaticMarkup } from 'react-dom/server'
import { fileUrl } from '../api/client'
import styles from '../styles/BarberMarker.module.css'
import type { NearbyBarber } from '../types'

const SIZE = 64
const SELECTED_SIZE = 80

function BarberMarker({ barber, selected }: { barber: NearbyBarber; selected: boolean }) {
  const classes = [styles.marker, barber.openNow ? '' : styles.closed, selected ? styles.selected : '']
  return (
    <div className={classes.join(' ')}>
      <div className={styles.avatar}>
        {barber.photoUrl ? <img src={fileUrl(barber.photoUrl)} alt="" /> : <span>{barber.displayName[0]}</span>}
      </div>
      {barber.openNow && <span className={styles.openDot} />}
      {barber.live && <span className={styles.liveBadge}>● LIVE</span>}
      <span className={styles.pill}>{barber.ratingAvg === null ? 'Yangi' : `⭐ ${barber.ratingAvg.toFixed(1)}`}</span>
    </div>
  )
}

// Leaflet markers take an HTML string, so the React marker is rendered to static markup
export function barberIcon(barber: NearbyBarber, selected: boolean) {
  const size = selected ? SELECTED_SIZE : SIZE
  return divIcon({
    html: renderToStaticMarkup(<BarberMarker barber={barber} selected={selected} />),
    className: styles.icon,
    iconSize: [size, size],
    iconAnchor: [size / 2, size / 2],
  })
}
