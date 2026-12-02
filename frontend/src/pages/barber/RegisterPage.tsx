import { useCallback, useState } from 'react'
import { createProfile, updateProfile, uploadProfilePhoto } from '../../api/barbers'
import { getMe } from '../../api/me'
import styles from '../../styles/Form.module.css'
import { useBackButton } from '../../telegram/useBackButton'
import type { BarberProfileSave, User } from '../../types'
import AddressStep from './register/AddressStep'
import HomeServiceStep from './register/HomeServiceStep'
import InfoStep from './register/InfoStep'
import PhotosStep from './register/PhotosStep'
import ServicesStep from './register/ServicesStep'
import TypeStep from './register/TypeStep'

const STEP_TITLES = ['Turi', "Ma'lumotlar", 'Manzil', 'Xizmatlar', 'Uyga chaqirish', 'Ish namunalari']

const EMPTY_PROFILE: BarberProfileSave = {
  type: 'BARBERSHOP',
  displayName: '',
  bio: '',
  experienceYears: null,
  address: '',
  lat: null,
  lng: null,
  homeServiceEnabled: false,
  homeServiceExtraPrice: null,
  homeServiceRadiusKm: null,
  depositPercent: 50,
  groupBookingEnabled: false,
}

export default function RegisterPage({ onDone }: { onDone: (user: User) => void }) {
  const [step, setStep] = useState(0)
  const [profile, setProfile] = useState(EMPTY_PROFILE)
  const [photo, setPhoto] = useState<File | null>(null)
  const [created, setCreated] = useState(false)

  const back = useCallback(() => setStep((s) => s - 1), [])
  useBackButton(back, step > 0)

  const next = () => setStep((s) => s + 1)
  const change = (patch: Partial<BarberProfileSave>) => setProfile((p) => ({ ...p, ...patch }))

  // The profile is created after the address step (services and photos need it), then only updated
  const save = async (patch: Partial<BarberProfileSave> = {}) => {
    const data = { ...profile, ...patch }
    setProfile(data)
    await (created ? updateProfile(data) : createProfile(data))
    setCreated(true)
    if (photo) {
      await uploadProfilePhoto(photo)
      setPhoto(null)
    }
    next()
  }

  return (
    <div className={styles.root}>
      <p className={styles.progress}>
        {step + 1}/{STEP_TITLES.length} · {STEP_TITLES[step]}
      </p>
      {step === 0 && (
        <TypeStep
          onSelect={(type) => {
            change({ type })
            next()
          }}
        />
      )}
      {step === 1 && (
        <InfoStep profile={profile} photo={photo} onChange={change} onPhotoChange={setPhoto} onNext={next} />
      )}
      {step === 2 && <AddressStep profile={profile} onChange={change} onSave={save} />}
      {step === 3 && <ServicesStep onNext={next} />}
      {step === 4 && <HomeServiceStep profile={profile} onSave={save} />}
      {step === 5 && <PhotosStep onFinish={async () => onDone(await getMe())} />}
    </div>
  )
}
