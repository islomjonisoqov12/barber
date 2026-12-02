import type { Coordinates } from '../hooks/useGeolocation'

// OpenStreetMap Nominatim: free address search, called only when the user submits the search field
export async function searchPlace(query: string): Promise<Coordinates | null> {
  const params = new URLSearchParams({ q: query, format: 'json', limit: '1', countrycodes: 'uz' })
  try {
    const response = await fetch(`https://nominatim.openstreetmap.org/search?${params}`)
    if (!response.ok) return null
    const results = (await response.json()) as { lat: string; lon: string }[]
    return results.length > 0 ? { lat: Number(results[0].lat), lng: Number(results[0].lon) } : null
  } catch {
    return null
  }
}

interface NominatimAddress {
  road?: string
  house_number?: string
  neighbourhood?: string
  suburb?: string
  quarter?: string
  city?: string
  town?: string
  village?: string
  county?: string
}

// Coordinates → "Street 12, district, city", called once per pick on the map
export async function reverseGeocode({ lat, lng }: Coordinates): Promise<string | null> {
  const params = new URLSearchParams({
    lat: String(lat),
    lon: String(lng),
    format: 'json',
    zoom: '18',
    addressdetails: '1',
    'accept-language': 'uz',
  })
  try {
    const response = await fetch(`https://nominatim.openstreetmap.org/reverse?${params}`)
    if (!response.ok) return null
    const result = (await response.json()) as { address?: NominatimAddress; display_name?: string }
    return formatAddress(result.address) ?? result.display_name ?? null
  } catch {
    return null
  }
}

function formatAddress(address: NominatimAddress | undefined): string | null {
  if (!address) return null
  const street = [address.road, address.house_number].filter(Boolean).join(' ')
  const area = address.neighbourhood ?? address.suburb ?? address.quarter
  const city = address.city ?? address.town ?? address.village ?? address.county
  const parts = [street, area, city].filter((part): part is string => Boolean(part))
  return parts.length > 0 ? [...new Set(parts)].join(', ') : null
}
