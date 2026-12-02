import { useState } from 'react'
import { useNavigate, useSearchParams } from 'react-router-dom'
import { createAnnouncement } from '../../api/announcements'
import { useAsyncAction } from '../../hooks/useAsyncAction'
import formStyles from '../../styles/Form.module.css'
import mapStyles from '../../styles/MapPage.module.css'
import { useBackButton } from '../../telegram/useBackButton'
import { useMainButton } from '../../telegram/useMainButton'
import { webApp } from '../../telegram/webApp'
import type { AnnouncementType } from '../../types'
import { isoDate, toInstant } from '../../utils/date'

const TYPES: { type: AnnouncementType; label: string }[] = [
  { type: 'DAY_OFF', label: '🚫 Dam olish' },
  { type: 'INFO', label: "📢 Ma'lumot" },
  { type: 'DISCOUNT', label: '🔥 Chegirma' },
]

export default function AnnouncePage() {
  const [params] = useSearchParams()
  const navigate = useNavigate()
  const [type, setType] = useState<AnnouncementType>((params.get('type') as AnnouncementType) ?? 'DAY_OFF')
  const [text, setText] = useState(params.get('text') ?? '')
  const [from, setFrom] = useState(`${isoDate()}T14:00`)
  const [to, setTo] = useState(`${isoDate()}T18:00`)
  useBackButton()

  const dayOff = type === 'DAY_OFF'
  const ready = text.trim() !== '' && (!dayOff || (from !== '' && to !== '' && from < to))

  const { run: publish, busy } = useAsyncAction(async () => {
    await createAnnouncement({
      type,
      text: text.trim(),
      offFrom: dayOff ? localToInstant(from) : undefined,
      offTo: dayOff ? localToInstant(to) : undefined,
    })
    webApp?.showAlert(dayOff ? "E'lon yuborildi. Shu vaqtdagi bronlar bekor qilinib, pul qaytarildi." : "E'lon yuborildi")
    navigate('/', { replace: true })
  })

  useMainButton("E'lon qilish", publish, ready && !busy)

  return (
    <div className={formStyles.root}>
      <h1 className={formStyles.title}>📢 E'lon qilish</h1>
      <div className={mapStyles.tabs}>
        {TYPES.map((option) => (
          <button
            key={option.type}
            type="button"
            className={option.type === type ? mapStyles.tabActive : mapStyles.tab}
            onClick={() => setType(option.type)}
          >
            {option.label}
          </button>
        ))}
      </div>
      {dayOff && (
        <>
          <label className={formStyles.field}>
            <span className={formStyles.label}>Qachondan</span>
            <input className={formStyles.input} type="datetime-local" value={from} onChange={(e) => setFrom(e.target.value)} />
          </label>
          <label className={formStyles.field}>
            <span className={formStyles.label}>Qachongacha</span>
            <input className={formStyles.input} type="datetime-local" value={to} onChange={(e) => setTo(e.target.value)} />
          </label>
          <p className={formStyles.hint}>Shu vaqtdagi bronlar bekor qilinadi va depozit mijozlarga qaytariladi.</p>
        </>
      )}
      <label className={formStyles.field}>
        <span className={formStyles.label}>Matn (obunachilarga yuboriladi)</span>
        <textarea
          className={formStyles.textarea}
          maxLength={500}
          placeholder={dayOff ? 'Masalan: Bugun tushdan keyin ishlamayman' : 'Masalan: Juma kuni 20% chegirma!'}
          value={text}
          onChange={(e) => setText(e.target.value)}
        />
      </label>
    </div>
  )
}

// datetime-local gives "YYYY-MM-DDTHH:mm" in Tashkent wall-clock time
function localToInstant(value: string): string {
  const [date, time] = value.split('T')
  return toInstant(date, time)
}
