import { QRCodeSVG } from 'qrcode.react'
import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { getCameraLink } from '../../api/live'
import { useAsyncAction } from '../../hooks/useAsyncAction'
import styles from '../../styles/Camera.module.css'
import formStyles from '../../styles/Form.module.css'
import { useBackButton } from '../../telegram/useBackButton'

export default function CameraSetupPage() {
  const navigate = useNavigate()
  const [url, setUrl] = useState<string | null>(null)
  useBackButton()

  const { run: createLink, busy } = useAsyncAction(async () => setUrl((await getCameraLink()).url))

  const openHere = () => {
    if (!url) return
    const link = new URL(url)
    navigate(link.pathname + link.search)
  }

  return (
    <div className={formStyles.root}>
      <h1 className={formStyles.title}>📷 Jonli kamera</h1>
      <p className={formStyles.hint}>
        Mijozlar ichkarida nechta odam kutayotganini o'zlari ko'radi. Kamerani ortiqcha telefon yoki planshetda oching va
        kutish joyiga qarating.
      </p>
      <p className={styles.signNote}>Sartaroshxonaga «Video kuzatuv olib boriladi» yozuvini osing.</p>
      {!url && (
        <button type="button" className={styles.startButton} disabled={busy} onClick={createLink}>
          Kamera havolasini olish
        </button>
      )}
      {url && (
        <>
          <div className={styles.qr}>
            <QRCodeSVG value={url} size={200} />
          </div>
          <p className={styles.link}>{url}</p>
          <p className={formStyles.hint}>Ikkinchi telefonda QR kodni skanerlang. Havola 7 kun amal qiladi.</p>
          <button type="button" className={formStyles.secondaryButton} onClick={openHere}>
            Shu telefonda ochish
          </button>
        </>
      )}
    </div>
  )
}
