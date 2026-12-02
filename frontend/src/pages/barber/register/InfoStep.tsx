import { useEffect, useMemo } from 'react'
import styles from '../../../styles/Form.module.css'
import { useMainButton } from '../../../telegram/useMainButton'
import type { BarberProfileSave } from '../../../types'

interface Props {
  profile: BarberProfileSave
  photo: File | null
  onChange: (patch: Partial<BarberProfileSave>) => void
  onPhotoChange: (photo: File | null) => void
  onNext: () => void
  buttonText?: string
}

export default function InfoStep(props: Props) {
  const { profile, photo, onChange, onPhotoChange, onNext, buttonText = 'Davom etish' } = props
  const preview = useMemo(() => (photo ? URL.createObjectURL(photo) : null), [photo])

  useEffect(() => {
    return () => {
      if (preview) URL.revokeObjectURL(preview)
    }
  }, [preview])

  useMainButton(buttonText, onNext, profile.displayName.trim() !== '')

  return (
    <>
      <h1 className={styles.title}>O'zingiz haqingizda</h1>
      <label className={styles.field}>
        {preview ? <img className={styles.avatar} src={preview} alt="" /> : <span className={styles.avatar} />}
        <span className={styles.label}>📷 Profil rasmini tanlash</span>
        <input
          className={styles.hiddenInput}
          type="file"
          accept="image/jpeg,image/png,image/webp"
          onChange={(e) => onPhotoChange(e.target.files?.[0] ?? null)}
        />
      </label>
      <label className={styles.field}>
        <span className={styles.label}>Ism yoki salon nomi</span>
        <input
          className={styles.input}
          maxLength={64}
          value={profile.displayName}
          onChange={(e) => onChange({ displayName: e.target.value })}
        />
      </label>
      <label className={styles.field}>
        <span className={styles.label}>Tajriba (yil)</span>
        <input
          className={styles.input}
          type="number"
          inputMode="numeric"
          min={0}
          max={70}
          value={profile.experienceYears ?? ''}
          onChange={(e) => onChange({ experienceYears: e.target.value === '' ? null : Number(e.target.value) })}
        />
      </label>
      <label className={styles.field}>
        <span className={styles.label}>Qisqacha bio</span>
        <textarea
          className={styles.textarea}
          maxLength={500}
          value={profile.bio}
          onChange={(e) => onChange({ bio: e.target.value })}
        />
      </label>
    </>
  )
}
