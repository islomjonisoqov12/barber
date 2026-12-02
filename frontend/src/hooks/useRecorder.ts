import { useEffect, useRef, useState } from 'react'

const MAX_MS = 60_000

// Records the microphone; stops by itself after a minute. onDone gets the audio once recording ends.
export function useRecorder(onDone: (audio: Blob) => void) {
  const [recording, setRecording] = useState(false)
  const [error, setError] = useState<string | null>(null)
  const recorder = useRef<MediaRecorder | null>(null)
  const timer = useRef<number | undefined>(undefined)
  const done = useRef(onDone)

  useEffect(() => {
    done.current = onDone
  }, [onDone])

  useEffect(() => () => recorder.current?.stream.getTracks().forEach((track) => track.stop()), [])

  async function start() {
    setError(null)
    try {
      const stream = await navigator.mediaDevices.getUserMedia({ audio: true })
      const chunks: Blob[] = []
      const media = new MediaRecorder(stream)
      media.ondataavailable = (event) => chunks.push(event.data)
      media.onstop = () => {
        stream.getTracks().forEach((track) => track.stop())
        done.current(new Blob(chunks, { type: media.mimeType }))
      }
      media.start()
      recorder.current = media
      setRecording(true)
      timer.current = window.setTimeout(stop, MAX_MS)
    } catch {
      setError("Mikrofonga ruxsat bering")
    }
  }

  function stop() {
    window.clearTimeout(timer.current)
    if (recorder.current?.state === 'recording') recorder.current.stop()
    setRecording(false)
  }

  return { recording, error, start, stop }
}
