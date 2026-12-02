import { useEffect, useState } from 'react'
import { getMe } from '../api/me'
import type { User } from '../types'

export function useCurrentUser() {
  const [user, setUser] = useState<User | null>(null)
  const [failed, setFailed] = useState(false)

  useEffect(() => {
    getMe()
      .then(setUser)
      .catch(() => setFailed(true))
  }, [])

  return { user, setUser, failed }
}
