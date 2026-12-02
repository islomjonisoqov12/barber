import { useState } from 'react'
import { understandVoice } from '../../api/voice'
import { loadLastLocation } from '../../hooks/useGeolocation'
import { useRecorder } from '../../hooks/useRecorder'
import formStyles from '../../styles/Form.module.css'
import styles from '../../styles/Profile.module.css'
import { useBackButton } from '../../telegram/useBackButton'
import type { VoiceBooking } from '../../types'
import VoiceProposal from './voice/VoiceProposal'

export default function VoicePage() {
  const [proposal, setProposal] = useState<VoiceBooking | null>(null)
  const [thinking, setThinking] = useState(false)
  useBackButton()

  const recorder = useRecorder((audio) => {
    setThinking(true)
    understandVoice(audio, loadLastLocation())
      .then(setProposal)
      .catch(() => undefined)
      .finally(() => setThinking(false))
  })

  const start = () => {
    setProposal(null)
    void recorder.start()
  }

  return (
    <div className={styles.root}>
      <h1 className={styles.name}>🎙 Ovozli bron</h1>
      <p className={styles.meta}>Masalan: «Ertaga kechki 5 da Akmalga soch olishga yozib qo'y»</p>
      <button
        type="button"
        className={formStyles.secondaryButton}
        disabled={thinking}
        onClick={recorder.recording ? recorder.stop : start}
      >
        {recorder.recording ? "⏹ To'xtatish" : thinking ? 'Tinglanmoqda...' : '🎙 Gapirish'}
      </button>
      {recorder.error && <p className={formStyles.hint}>{recorder.error}</p>}
      {proposal && (
        <>
          <p className={styles.reviewText}>Eshitdim: «{proposal.transcript}»</p>
          <VoiceProposal key={proposal.transcript} proposal={proposal} />
        </>
      )}
    </div>
  )
}
