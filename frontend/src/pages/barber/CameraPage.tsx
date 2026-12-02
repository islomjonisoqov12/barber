import { useEffect, useRef, useState } from 'react'
import { useSearchParams } from 'react-router-dom'
import { sendLiveFrame } from '../../api/live'
import EmptyState from '../../components/EmptyState'
import { useCameraStream } from '../../hooks/useCameraStream'
import styles from '../../styles/Camera.module.css'
import formStyles from '../../styles/Form.module.css'

const FRAME_MS = 10_000
// Shrinking to 160x90 on the device makes faces unrecognisable before anything leaves the phone
const FRAME_WIDTH = 160
const FRAME_HEIGHT = 90
const JPEG_QUALITY = 0.7

// Opened from the barber panel link or QR, often on a spare phone in a plain browser
export default function CameraPage() {
  const token = useSearchParams()[0].get('token')
  const videoRef = useRef<HTMLVideoElement>(null)
  const { running, start, stop } = useCameraStream(videoRef)
  const [status, setStatus] = useState('')

  useEffect(() => {
    if (!running || !token) return
    const send = () => {
      const frame = pixelatedFrame(videoRef.current)
      if (!frame) return
      sendLiveFrame(token, frame)
        .then(() => setStatus(`✅ Oxirgi kadr: ${new Date().toLocaleTimeString('ru-RU')}`))
        .catch((e: Error) => setStatus(`⚠️ ${e.message}`))
    }
    send()
    const id = setInterval(send, FRAME_MS)
    return () => clearInterval(id)
  }, [running, token])

  if (!token) return <EmptyState text="Havola noto'g'ri. Sartarosh panelidan yangi havola oling" />

  const toggle = () => {
    if (running) {
      stop()
      setStatus("Kamera o'chirildi")
    } else {
      start().catch(() => setStatus('⚠️ Kameraga ruxsat berilmadi'))
    }
  }

  return (
    <div className={formStyles.root}>
      <h1 className={formStyles.title}>📷 Jonli kamera</h1>
      <video ref={videoRef} className={styles.preview} muted playsInline />
      <button type="button" className={running ? formStyles.secondaryButton : styles.startButton} onClick={toggle}>
        {running ? "⏹ Kamerani o'chirish" : '▶️ Kamerani yoqish'}
      </button>
      {status && <p className={formStyles.hint}>{status}</p>}
      <ul className={styles.rules}>
        <li>Kamerani faqat kutish joyiga qarating.</li>
        <li>Har 10 soniyada 160×90 pikselli kadr yuboriladi — yuzlar tanilmaydi, ovoz yozilmaydi.</li>
        <li>Faqat oxirgi kadr saqlanadi, tarix yo'q.</li>
        <li>Ish tugaganda kamerani o'chiring.</li>
      </ul>
    </div>
  )
}

function pixelatedFrame(video: HTMLVideoElement | null): string | null {
  if (!video || video.readyState < video.HAVE_CURRENT_DATA) return null
  const canvas = document.createElement('canvas')
  canvas.width = FRAME_WIDTH
  canvas.height = FRAME_HEIGHT
  canvas.getContext('2d')?.drawImage(video, 0, 0, FRAME_WIDTH, FRAME_HEIGHT)
  return canvas.toDataURL('image/jpeg', JPEG_QUALITY).split(',')[1]
}
