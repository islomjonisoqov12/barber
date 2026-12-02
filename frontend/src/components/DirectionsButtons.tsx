import formStyles from '../styles/Form.module.css'
import { webApp } from '../telegram/webApp'

export default function DirectionsButtons({ lat, lng }: { lat: number; lng: number }) {
  const open = (url: string) => webApp?.openLink(url)

  return (
    <>
      <button
        type="button"
        className={formStyles.secondaryButton}
        onClick={() => open(`https://www.google.com/maps/dir/?api=1&destination=${lat},${lng}`)}
      >
        🧭 Google
      </button>
      <button
        type="button"
        className={formStyles.secondaryButton}
        onClick={() => open(`https://yandex.uz/maps/?rtext=~${lat},${lng}&rtt=auto`)}
      >
        🧭 Yandex
      </button>
    </>
  )
}
