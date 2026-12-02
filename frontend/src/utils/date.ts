// Barbers work in Tashkent, so dates and times are always shown in its zone
const TIME_ZONE = 'Asia/Tashkent'
const WEEKDAYS = ['Ya', 'Du', 'Se', 'Cho', 'Pay', 'Ju', 'Sha']
const DAY_MS = 24 * 60 * 60 * 1000

const isoDateFormat = new Intl.DateTimeFormat('en-CA', { timeZone: TIME_ZONE })
const timeFormat = new Intl.DateTimeFormat('ru-RU', { timeZone: TIME_ZONE, hour: '2-digit', minute: '2-digit' })
const dayMonthFormat = new Intl.DateTimeFormat('ru-RU', { timeZone: TIME_ZONE, day: '2-digit', month: '2-digit' })

/** "YYYY-MM-DD" in Tashkent */
export function isoDate(date: Date = new Date()): string {
  return isoDateFormat.format(date)
}

export function nextDays(count: number): string[] {
  const now = Date.now()
  return Array.from({ length: count }, (_, i) => isoDate(new Date(now + i * DAY_MS)))
}

export function dayLabel(iso: string): string {
  if (iso === isoDate()) return 'Bugun'
  if (iso === isoDate(new Date(Date.now() + DAY_MS))) return 'Ertaga'
  const [year, month, day] = iso.split('-').map(Number)
  return `${WEEKDAYS[new Date(year, month - 1, day).getDay()]} ${day}`
}

export function formatTime(instant: string): string {
  return timeFormat.format(new Date(instant))
}

export function formatDayTime(instant: string): string {
  return `${dayLabel(isoDate(new Date(instant)))} ${formatTime(instant)}`
}

export function formatDate(instant: string): string {
  return dayMonthFormat.format(new Date(instant))
}

/** "Bugun 14:00–18:00" or "Bugun 14:00 – Ertaga 10:00" */
export function formatPeriod(from: string, to: string): string {
  const sameDay = isoDate(new Date(from)) === isoDate(new Date(to))
  return sameDay ? `${formatDayTime(from)}–${formatTime(to)}` : `${formatDayTime(from)} – ${formatDayTime(to)}`
}

/** Tashkent wall-clock date and time ("2025-05-01", "15:30") as an ISO instant; Tashkent is UTC+5 all year */
export function toInstant(date: string, time: string): string {
  return new Date(`${date}T${time}:00+05:00`).toISOString()
}

/** The last `days` days including today, as [from, to] ISO dates */
export function lastDays(days: number): [string, string] {
  return [isoDate(new Date(Date.now() - (days - 1) * DAY_MS)), isoDate()]
}
