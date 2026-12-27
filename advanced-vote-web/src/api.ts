const CONNECTION_ERROR = '서버에 연결할 수 없습니다. 잠시 후 다시 시도해 주세요.'

export type CreatePollRequest = {
  title: string
  description: string
  pin: string
  candidateDates: string[]
}

export function createPoll(request: CreatePollRequest): Promise<{ id: string }> {
  return send('POST', '/polls', request)
}

async function send<T>(method: string, path: string, body?: unknown): Promise<T> {
  const response = await fetch(`/api${path}`, {
    method,
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(body),
  }).catch(() => {
    throw new Error(CONNECTION_ERROR)
  })
  if (!response.ok) {
    const error = await response.json().catch(() => null)
    throw new Error(error?.message ?? CONNECTION_ERROR)
  }
  return response.json()
}
