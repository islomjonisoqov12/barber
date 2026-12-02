import { type ReactNode, useState } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import { uploadProfilePhoto } from '../../api/barbers'
import EmptyState from '../../components/EmptyState'
import { useMyProfile } from '../../hooks/useMyProfile'
import styles from '../../styles/Form.module.css'
import { useBackButton } from '../../telegram/useBackButton'
import type { BarberProfileSave } from '../../types'
import AddressStep from './register/AddressStep'
import HomeServiceStep from './register/HomeServiceStep'
import InfoStep from './register/InfoStep'
import PhotosStep from './register/PhotosStep'
import DepositStep from './settings/DepositStep'
import GroupBookingStep from './settings/GroupBookingStep'
import HolidayModeStep from './settings/HolidayModeStep'
import WorkingHoursEditor from './settings/WorkingHoursEditor'

const SAVE = 'Saqlash'

// One settings section per page, reusing the registration steps so both screens stay the same
export default function SettingsSectionPage() {
  const section = useParams().section
  const navigate = useNavigate()
  const { profile, change, save } = useMyProfile()
  const [photo, setPhoto] = useState<File | null>(null)
  useBackButton()

  const saveAndBack = async (patch: Partial<BarberProfileSave> = {}) => {
    await save(patch)
    if (photo) await uploadProfilePhoto(photo)
    navigate(-1)
  }

  if (section === 'hours') return <Wrapper><WorkingHoursEditor onSaved={() => navigate(-1)} /></Wrapper>
  if (section === 'photos') return <Wrapper><PhotosStep onFinish={async () => navigate(-1)} /></Wrapper>
  if (!profile) return <EmptyState text="Yuklanmoqda..." />

  return (
    <Wrapper>
      {section === 'info' && (
        <InfoStep
          profile={profile}
          photo={photo}
          onChange={change}
          onPhotoChange={setPhoto}
          onNext={() => saveAndBack().catch(() => undefined)}
          buttonText={SAVE}
        />
      )}
      {section === 'address' && (
        <AddressStep profile={profile} onChange={change} onSave={() => saveAndBack()} buttonText={SAVE} />
      )}
      {section === 'home' && <HomeServiceStep profile={profile} onSave={saveAndBack} buttonText={SAVE} />}
      {section === 'deposit' && <DepositStep profile={profile} onSave={saveAndBack} />}
      {section === 'group' && <GroupBookingStep profile={profile} onSave={saveAndBack} />}
      {section === 'holiday' && <HolidayModeStep until={profile.holidayModeUntil} onDone={() => navigate(-1)} />}
    </Wrapper>
  )
}

function Wrapper({ children }: { children: ReactNode }) {
  return <div className={styles.root}>{children}</div>
}
