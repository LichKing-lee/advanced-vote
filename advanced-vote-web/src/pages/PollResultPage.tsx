import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router'
import { getPoll, getPollResult, type DateRank, type Participant, type Poll, type PollResult } from '../api'
import { formatDate } from '../date'

export default function PollResultPage() {
  const id = useParams().id!
  const [loaded, setLoaded] = useState<{ poll: Poll; result: PollResult }>()
  const [loadError, setLoadError] = useState('')

  useEffect(() => {
    Promise.all([getPoll(id), getPollResult(id)])
      .then(([poll, result]) => setLoaded({ poll, result }))
      .catch((error: Error) => setLoadError(error.message))
  }, [id])

  if (loadError) {
    return (
      <p role="alert" className="error">
        {loadError}
      </p>
    )
  }
  if (!loaded) {
    return <p role="status">불러오는 중이에요.</p>
  }

  const { poll, result } = loaded
  return (
    <div className="stack">
      <header>
        <h1>{poll.title}</h1>
        {poll.description && <p className="description">{poll.description}</p>}
      </header>
      {result.participantCount === 0 ? (
        <p>아직 응답이 없어요.</p>
      ) : (
        <section aria-label="추천 순위">
          <div className="section-header">{result.participantCount}명이 응답했어요</div>
          <ol className="date-ranks">
            {result.dates.map((dateRank) => (
              <DateRankItem
                key={dateRank.date}
                dateRank={dateRank}
                tied={result.dates.filter(({ rank }) => rank === dateRank.rank).length > 1}
                participants={result.participants}
              />
            ))}
          </ol>
        </section>
      )}
      <Link to={`/polls/${id}`} className="secondary">
        투표하러 가기
      </Link>
      <Link to={`/polls/${id}/edit`} className="manage-link">
        투표 관리
      </Link>
    </div>
  )
}

type DateRankItemProps = {
  dateRank: DateRank
  tied: boolean
  participants: Participant[]
}

function DateRankItem({ dateRank: { rank, date, availableCount }, tied, participants }: DateRankItemProps) {
  const everyoneAvailable = availableCount === participants.length
  const first = participants.filter((participant) => participant.firstChoiceDates.includes(date))
  const second = participants.filter((participant) => participant.secondChoiceDates.includes(date))
  const unavailable = participants.filter((participant) => !first.includes(participant) && !second.includes(participant))

  return (
    <li>
      <div className="date-rank-header">
        <span>
          {tied && '공동 '}
          {rank}위
        </span>
        <strong>{formatDate(date)}</strong>
        <span className={everyoneAvailable ? 'everyone' : ''}>{everyoneAvailable ? '모두 가능' : `${availableCount}명 가능`}</span>
      </div>
      <Names label="1순위" participants={first} />
      <Names label="2순위" participants={second} />
      <Names label="불가" participants={unavailable} />
    </li>
  )
}

function Names({ label, participants }: { label: string; participants: Participant[] }) {
  if (participants.length === 0) {
    return null
  }
  return (
    <div className="names">
      <span>
        {label} {participants.length}명
      </span>
      <span>{participants.map(({ name }) => name).join(', ')}</span>
    </div>
  )
}
