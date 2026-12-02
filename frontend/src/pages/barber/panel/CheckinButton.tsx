import { checkIn } from '../../../api/bookings'
import formStyles from '../../../styles/Form.module.css'
import { webApp } from '../../../telegram/webApp'

export default function CheckinButton({ onCheckedIn }: { onCheckedIn: () => void }) {
  if (!webApp?.showScanQrPopup) return null

  const scan = () =>
    webApp?.showScanQrPopup?.({ text: 'Mijozning QR kodini skanerlang' }, (code) => {
      checkIn(code)
        .then((booking) => {
          webApp?.showAlert(`✅ ${booking.client.firstName} keldi va navbatga qo'shildi`)
          onCheckedIn()
        })
        .catch(() => undefined)
      return true
    })

  return (
    <button type="button" className={formStyles.secondaryButton} onClick={scan}>
      📷 Check-in
    </button>
  )
}
