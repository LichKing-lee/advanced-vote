const CONNECTION_ERROR = '서버에 연결할 수 없습니다. 잠시 후 다시 시도해 주세요.'

export type PollRequest = {
  title: string
  description: string
  pin: string
  candidateDates: string[]
}

export type Poll = {
  id: string
  title: string
  description: string | null
  candidateDates: string[]
}

export type DateRank = {
  rank: number
  date: string
  availableCount: number
  firstChoiceCount: number
  secondChoiceCount: number
}

export type Participant = {
  name: string
  firstChoiceDates: string[]
  secondChoiceDates: string[]
}

export type PollResult = {
  participantCount: number
  dates: DateRank[]
  participants: Participant[]
}

export type BallotRequest = {
  participantName: string
  pin: string
  firstChoiceDates: string[]
  secondChoiceDates: string[]
}

export function createPoll(request: PollRequest): Promise<{ id: string }> {
  return send('POST', '/polls', request)
}

export function getPoll(id: string): Promise<Poll> {
  return send('GET', `/polls/${id}`)
}

export function editPoll(id: string, request: PollRequest): Promise<void> {
  return send('PUT', `/polls/${id}`, request)
}

export function deletePoll(id: string, pin: string): Promise<void> {
  return send('DELETE', `/polls/${id}`, { pin })
}

export function getPollResult(id: string): Promise<PollResult> {
  return send('GET', `/polls/${id}/result`)
}

export function submitBallot(pollId: string, request: BallotRequest): Promise<{ id: string }> {
  return send('POST', `/polls/${pollId}/ballots`, request)
}

export function editBallot(pollId: string, request: BallotRequest): Promise<void> {
  return send('PUT', `/polls/${pollId}/ballots`, request)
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
  return response.status === 204 ? (undefined as T) : response.json()
}
