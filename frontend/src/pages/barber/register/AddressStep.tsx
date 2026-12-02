import { useRef, useState } from 'react'
import { reverseGeocode } from '../../../api/geocoding'
import LocationPicker from '../../../components/LocationPicker'
import { useAsyncAction } from '../../../hooks/useAsyncAction'
import { type Coordinates, locationDenied, openLocationSettings, useGeolocation } from '../../../hooks/useGeolocation'
import styles from '../../../styles/Form.module.css'
import { useMainButton } from '../../../telegram/useMainButton'
import { confirm, webApp } from '../../../telegram/webApp'
import type { BarberProfileSave } from '../../../types'

interface Props {
  profile: BarberProfileSave
  onChange: (patch: Partial<BarberProfileSave>) => void
  onSave: () => Promise<void>
  buttonText?: string
}

export default function AddressStep({ profile, onChange, onSave, buttonText = 'Saqlash va davom etish' }: Props) {
  const { locate, locating } = useGeolocation()
  const { pick, resolving } = useAddressLookup(onChange)
  const { run: save, busy } = useAsyncAction(onSave)

  // Always clickable: a greyed-out Telegram button gives no hint about what is missing
  useMainButton(buttonText, () => {
    if (profile.lat === null) webApp?.showAlert('Xaritada joyingizni belgilang')
    else if (profile.address.trim() === '') webApp?.showAlert("Manzilni yozing (ko'cha, uy, mo'ljal)")
    else void save()
  }, !busy && !resolving)

  const fillCurrentLocation = async () => {
    const location = await locate()
    if (location) pick(location)
    else if (locationDenied() && (await confirm('Joylashuvga ruxsat berilmagan. Sozlamalarni ochasizmi?'))) {
      openLocationSettings()
    } else webApp?.showAlert("Joylashuvni aniqlab bo'lmadi. Xaritada joyni bosib belgilang.")
  }

  return (
    <>
      <h1 className={styles.title}>Manzil</h1>
      <p className={styles.hint}>Xaritada joyingizni bosib belgilang — manzil o'zi yoziladi.</p>
      <LocationPicker lat={profile.lat} lng={profile.lng} onChange={(lat, lng) => pick({ lat, lng })} />
      <button type="button" className={styles.secondaryButton} disabled={locating} onClick={fillCurrentLocation}>
        {locating ? 'Aniqlanmoqda...' : '📍 Joriy joylashuvim'}
      </button>
      <label className={styles.field}>
        <span className={styles.label}>Manzil (ko'cha, uy, mo'ljal)</span>
        <input
          className={styles.input}
          maxLength={255}
          value={profile.address}
          placeholder={resolving ? 'Manzil aniqlanmoqda...' : undefined}
          onChange={(e) => onChange({ address: e.target.value })}
        />
      </label>
    </>
  )
}

// Each new pick fills the address field; only the latest pick wins if answers arrive out of order
function useAddressLookup(onChange: Props['onChange']) {
  const [resolving, setResolving] = useState(false)
  const latest = useRef(0)

  const pick = async (point: Coordinates) => {
    const request = ++latest.current
    onChange({ lat: point.lat, lng: point.lng, address: '' })
    setResolving(true)
    const address = await reverseGeocode(point)
    if (request !== latest.current) return
    setResolving(false)
    if (address) onChange({ address: address.slice(0, 255) })
  }

  return { pick, resolving }
}
