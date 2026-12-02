import { type RefObject, useCallback, useEffect, useRef, useState } from 'react'

// Back camera, no sound: only the waiting area is filmed
const CONSTRAINTS: MediaStreamConstraints = { video: { facingMode: 'environment' }, audio: false }

export function useCameraStream(videoRef: RefObject<HTMLVideoElement | null>) {
  const [running, setRunning] = useState(false)
  const streamRef = useRef<MediaStream | null>(null)
  const wakeLockRef = useRef<WakeLockSentinel | null>(null)

  const stop = useCallback(() => {
    streamRef.current?.getTracks().forEach((track) => track.stop())
    streamRef.current = null
    wakeLockRef.current?.release().catch(() => undefined)
    wakeLockRef.current = null
    setRunning(false)
  }, [])

  const start = async () => {
    const stream = await navigator.mediaDevices.getUserMedia(CONSTRAINTS)
    streamRef.current = stream
    if (videoRef.current) {
      videoRef.current.srcObject = stream
      await videoRef.current.play()
    }
    // Keeps the spare phone screen on while it films
    wakeLockRef.current = (await navigator.wakeLock?.request('screen').catch(() => null)) ?? null
    setRunning(true)
  }

  useEffect(() => stop, [stop])

  return { running, start, stop }
}
