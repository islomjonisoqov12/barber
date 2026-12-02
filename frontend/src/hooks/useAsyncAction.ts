import { useState } from 'react'

// Runs a save action once at a time; API errors are already shown to the user by api/client
export function useAsyncAction<A extends unknown[]>(action: (...args: A) => Promise<unknown>) {
  const [busy, setBusy] = useState(false)

  const run = async (...args: A) => {
    if (busy) return
    setBusy(true)
    try {
      await action(...args)
    } catch {
      // shown by api/client
    } finally {
      setBusy(false)
    }
  }

  return { run, busy }
}
