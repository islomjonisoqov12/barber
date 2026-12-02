import { useState } from 'react'
import OptionCard from '../../../components/OptionCard'
import { useAsyncAction } from '../../../hooks/useAsyncAction'
import styles from '../../../styles/Form.module.css'
import { useMainButton } from '../../../telegram/useMainButton'
import type { BarberProfileSave } from '../../../types'

interface Props {
  profile: BarberProfileSave
  onSave: (patch: Partial<BarberProfileSave>) => Promise<void>
}

export default function GroupBookingStep({ profile, onSave }: Props) {
  const [enabled, setEnabled] = useState(profile.groupBookingEnabled)
  const { run: save, busy } = useAsyncAction(() => onSave({ groupBookingEnabled: enabled }))

  useMainButton('Saqlash', save, !busy)

  return (
    <>
      <h1 className={styles.title}>To'y paketi</h1>
      <p className={styles.hint}>
        Mijoz bir nechta odamni (2–12) sizga ketma-ket yozadi, masalan to'y kuni ertalab. Har kim o'z depozitini to'laydi.
      </p>
      <OptionCard icon="💍" title="Qabul qilaman" description="Profilingizda «To'y paketi» tugmasi chiqadi"
        selected={enabled} onClick={() => setEnabled(true)} />
      <OptionCard icon="🚫" title="Qabul qilmayman" description="Faqat oddiy bronlar"
        selected={!enabled} onClick={() => setEnabled(false)} />
    </>
  )
}
