export class ApiError extends Error {
  constructor(public status: number, message: string) {
    super(message)
  }
}

async function request<T>(path: string, options?: RequestInit): Promise<T> {
  let response: Response
  try {
    response = await fetch(path, { ...options, cache: 'no-store', redirect: 'error' })
  } catch {
    throw new Error('Could not reach Polar Bookshop. Please try again.')
  }
  if (!response.ok) {
    const body = await response.json().catch(() => null)
    const message = response.status === 401
      ? 'Please sign in to continue.'
      : body?.detail || body?.message || `The request failed (HTTP ${response.status}).`
    throw new ApiError(response.status, message)
  }
  return response.json()
}

export function get<T>(path: string): Promise<T> {
  return request<T>(path)
}

export function getCsrf() {
  return get<{ headerName: string; parameterName: string; token: string }>('/csrf')
}

export async function post<T>(path: string, body: unknown): Promise<T> {
  const csrf = await getCsrf()
  return request<T>(path, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json', [csrf.headerName]: csrf.token },
    body: JSON.stringify(body),
  })
}
