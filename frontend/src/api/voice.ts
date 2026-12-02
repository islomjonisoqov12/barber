import type { VoiceBooking } from '../types'
import { postForm } from './client'

export function understandVoice(audio: Blob, location: { lat: number; lng: number } | null) {
  const form = new FormData()
  form.append('audio', audio, 'voice.webm')
  const query = location ? `?lat=${location.lat}&lng=${location.lng}` : ''
  return postForm<VoiceBooking>(`/voice/booking${query}`, form)
}
