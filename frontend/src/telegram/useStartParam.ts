import { useEffect } from 'react'
import { useNavigate } from 'react-router-dom'
import { webApp } from './webApp'

// "t.me/<bot>?startapp=group_<code>" opens the app with a start parameter; send the user to the matching page once
export function useStartParam() {
  const navigate = useNavigate()

  useEffect(() => {
    const param = webApp?.initDataUnsafe.start_param
    if (param?.startsWith('group_')) navigate(`/group/join/${param.slice('group_'.length)}`, { replace: true })
  }, [navigate])
}
