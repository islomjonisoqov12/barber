interface TelegramButton {
  show(): void
  hide(): void
  onClick(callback: () => void): void
  offClick(callback: () => void): void
}

interface TelegramMainButton extends TelegramButton {
  setText(text: string): void
  enable(): void
  disable(): void
}

interface TelegramLocationManager {
  isInited: boolean
  isLocationAvailable: boolean
  isAccessRequested: boolean
  isAccessGranted: boolean
  init(callback: () => void): void
  openSettings(): void
  getLocation(callback: (location: { latitude: number; longitude: number } | null) => void): void
}

interface TelegramWebApp {
  initData: string
  isVersionAtLeast(version: string): boolean
  ready(): void
  expand(): void
  showAlert(message: string): void
  showConfirm(message: string, callback: (confirmed: boolean) => void): void
  requestContact(callback: (shared: boolean) => void): void
  openLink(url: string): void
  openTelegramLink(url: string): void
  onEvent(event: 'viewportChanged' | 'activated', callback: () => void): void
  offEvent(event: 'viewportChanged' | 'activated', callback: () => void): void
  initDataUnsafe: { start_param?: string }
  // Returning true from the callback closes the scanner
  showScanQrPopup?(params: { text?: string }, callback: (text: string) => boolean | void): void
  closeScanQrPopup?(): void
  disableVerticalSwipes?(): void
  enableVerticalSwipes?(): void
  HapticFeedback?: { notificationOccurred(type: 'success' | 'error' | 'warning'): void }
  BackButton: TelegramButton
  MainButton: TelegramMainButton
  LocationManager?: TelegramLocationManager
}

declare global {
  interface Window {
    Telegram?: { WebApp: TelegramWebApp }
  }
}

export const webApp = window.Telegram?.WebApp

// The SDK script also loads in a normal browser, but initData is only filled inside Telegram
export const isInsideTelegram = Boolean(webApp?.initData)

export function confirm(message: string): Promise<boolean> {
  return new Promise((resolve) => {
    if (webApp) webApp.showConfirm(message, resolve)
    else resolve(false)
  })
}

export function initWebApp() {
  webApp?.ready()
  webApp?.expand()
}

// Telegram share sheet: the user picks a chat to send the link to
export function shareLink(url: string, text: string) {
  const share = `https://t.me/share/url?url=${encodeURIComponent(url)}&text=${encodeURIComponent(text)}`
  if (webApp) webApp.openTelegramLink(share)
  else window.open(share, '_blank')
}
