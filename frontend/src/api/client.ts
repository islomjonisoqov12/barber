import { isInsideTelegram, webApp } from '../telegram/webApp'
import type { ApiErrorBody } from '../types'

type Method = 'GET' | 'POST' | 'PUT' | 'PATCH' | 'DELETE'

// Same origin by default: the backend serves the built app, and the Vite dev server proxies /api
const API_URL: string = import.meta.env.VITE_API_URL ?? '/api'

export class ApiError extends Error {
  constructor(
    readonly status: number,
    message: string,
  ) {
    super(message)
  }
}

export function api<T>(path: string, method: Method = 'GET', body?: unknown): Promise<T> {
  return request<T>(path, method, body === undefined ? undefined : JSON.stringify(body), true)
}

export function upload<T>(path: string, file: File): Promise<T> {
  const form = new FormData()
  form.append('file', file)
  return postForm<T>(path, form)
}

export function postForm<T>(path: string, form: FormData): Promise<T> {
  return request<T>(path, 'POST', form, false)
}

// Backend returns uploaded files as "/uploads/..." paths on its own origin
export function fileUrl(path: string): string {
  return new URL(path, new URL(API_URL, window.location.origin)).href
}

async function request<T>(path: string, method: Method, body: BodyInit | undefined, json: boolean): Promise<T> {
  const response = await send(path, method, body, json)
  if (!response.ok) {
    throw fail(await readError(response))
  }
  return response.status === 204 ? (undefined as T) : response.json()
}

async function send(path: string, method: Method, body: BodyInit | undefined, json: boolean): Promise<Response> {
  const headers: Record<string, string> = { Authorization: `tma ${webApp?.initData ?? ''}` }
  if (json) headers['Content-Type'] = 'application/json'
  try {
    return await fetch(API_URL + path, { method, headers, body })
  } catch {
    throw fail(new ApiError(0, "Server bilan aloqa yo'q. Internetni tekshiring"))
  }
}

async function readError(response: Response): Promise<ApiError> {
  const body = (await response.json().catch(() => null)) as ApiErrorBody | null
  return new ApiError(response.status, body?.message ?? 'Kutilmagan xatolik')
}

function fail(error: ApiError): ApiError {
  // The camera page also runs in a plain browser, where Telegram popups are not available
  if (isInsideTelegram) webApp?.showAlert(error.message)
  return error
}
