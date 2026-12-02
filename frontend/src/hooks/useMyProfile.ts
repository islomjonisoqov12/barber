import { useEffect, useState } from 'react'
import { getMyProfile, updateProfile } from '../api/barbers'
import type { BarberProfile, BarberProfileSave } from '../types'

// The barber's own profile for the settings pages; save() sends the whole editable part with the patch applied
export function useMyProfile() {
  const [profile, setProfile] = useState<BarberProfile | null>(null)

  useEffect(() => {
    getMyProfile()
      .then(setProfile)
      .catch(() => undefined)
  }, [])

  const change = (patch: Partial<BarberProfileSave>) => setProfile((p) => (p ? { ...p, ...patch } : p))

  const save = async (patch: Partial<BarberProfileSave> = {}) => {
    if (!profile) return
    setProfile(await updateProfile(toSaveData({ ...profile, ...patch })))
  }

  return { profile, change, save }
}

function toSaveData(p: BarberProfile): BarberProfileSave {
  return {
    type: p.type,
    displayName: p.displayName,
    bio: p.bio ?? '',
    experienceYears: p.experienceYears,
    address: p.address,
    lat: p.lat,
    lng: p.lng,
    homeServiceEnabled: p.homeServiceEnabled,
    homeServiceExtraPrice: p.homeServiceExtraPrice,
    homeServiceRadiusKm: p.homeServiceRadiusKm,
    depositPercent: p.depositPercent,
    groupBookingEnabled: p.groupBookingEnabled,
  }
}
