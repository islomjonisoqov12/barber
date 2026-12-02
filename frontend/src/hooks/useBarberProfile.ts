import { useCallback, useEffect, useState } from 'react'
import { getBarberAnnouncements } from '../api/announcements'
import { getBarber, getBarberPhotos, getBarberServices } from '../api/barbers'
import type { Announcement, BarberDetails, BarberService, PortfolioPhoto } from '../types'

interface ProfileData {
  barber: BarberDetails
  services: BarberService[]
  photos: PortfolioPhoto[]
  announcements: Announcement[]
}

export function useBarberProfile(id: number) {
  const [data, setData] = useState<ProfileData | null>(null)
  const [failed, setFailed] = useState(false)

  const reload = useCallback(
    () =>
      Promise.all([getBarber(id), getBarberServices(id), getBarberPhotos(id), getBarberAnnouncements(id)])
        .then(([barber, services, photos, announcements]) => setData({ barber, services, photos, announcements }))
        .catch(() => setFailed(true)),
    [id],
  )

  useEffect(() => {
    reload()
  }, [reload])

  return { data, failed, reload }
}
