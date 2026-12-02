import { useState } from 'react'
import { runPrediction } from '../../api/stats'
import { useAsyncAction } from '../../hooks/useAsyncAction'
import formStyles from '../../styles/Form.module.css'
import styles from '../../styles/Stats.module.css'
import type { RebookSuggestion } from '../../types'
import { formatDayTime } from '../../utils/date'

// Demo of smart rebooking: sends the bot suggestion to one client right now
export default function PredictionCard() {
  const [clientId, setClientId] = useState('')
  const [result, setResult] = useState<RebookSuggestion | null>(null)
  const { run, busy } = useAsyncAction(async () => setResult(await runPrediction(Number(clientId))))

  return (
    <section className={styles.root}>
      <h2 className={formStyles.label}>🔮 Aqlli eslatma (demo)</h2>
      <div className={formStyles.row}>
        <input
          className={formStyles.input}
          inputMode="numeric"
          placeholder="Mijoz ID"
          value={clientId}
          onChange={(e) => setClientId(e.target.value.replace(/\D/g, ''))}
        />
        <button type="button" className={formStyles.secondaryButton} disabled={!clientId || busy} onClick={run}>
          Hozir yuborish
        </button>
      </div>
      {result && (
        <p className={formStyles.hint}>
          ✅ {result.clientName}ga yuborildi: {result.barberName}, {result.serviceName},{' '}
          {formatDayTime(result.suggestedTime)}
        </p>
      )}
    </section>
  )
}
