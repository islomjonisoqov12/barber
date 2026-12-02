import { useEffect } from 'react'
import { useMap } from 'react-leaflet'
import { webApp } from '../telegram/webApp'

// Leaflet measures its container once. When Telegram collapses the Mini App and opens it again the container
// changes size without a window resize Leaflet notices, so the map kept drawing as a thin strip.
export default function MapSizeWatcher() {
  const map = useMap()

  useEffect(() => {
    const refresh = () => map.invalidateSize()
    const onVisible = () => {
      if (document.visibilityState === 'visible') refresh()
    }
    const observer = new ResizeObserver(refresh)
    observer.observe(map.getContainer())
    webApp?.onEvent('viewportChanged', refresh)
    webApp?.onEvent('activated', refresh)
    document.addEventListener('visibilitychange', onVisible)
    return () => {
      observer.disconnect()
      webApp?.offEvent('viewportChanged', refresh)
      webApp?.offEvent('activated', refresh)
      document.removeEventListener('visibilitychange', onVisible)
    }
  }, [map])

  return null
}
