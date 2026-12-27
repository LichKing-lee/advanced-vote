import { useEffect, useState, type FormEvent } from 'react'
import { Link, useParams } from 'react-router'
import { getPoll, submitBallot, type Poll } from '../api'
import DateChoices, { type Choice } from '../components/DateChoices'
import PinInput from '../components/PinInput'
import { formatDate } from '../date'

export default function BallotPage() {
  const id = useParams().id!
  const [poll, setPoll] = useState<Poll>()
  const [loadError, setLoadError] = useState('')

  useEffect(() => {
    getPoll(id)
      .then(setPoll)
      .catch((error: Error) => setLoadError(error.message))
  }, [id])

  if (loadError) {
    return (
      <p role="alert" className="error">
        {loadError}
      </p>
    )
  }
  if (!poll) {
    return <p role="status">불러오는 중이에요.</p>
  }
  return <BallotForm poll={poll} />
}

function BallotForm({ poll }: { poll: Poll }) {
  const [choices, setChoices] = useState<Record<string, Choice>>({})
  const [participantName, setParticipantName] = useState('')
  const [pin, setPin] = useState('')
  const [submitting, setSubmitting] = useState(false)
  const [errorMessage, setErrorMessage] = useState('')
  const [submitted, setSubmitted] = useState(false)

  const firstChoiceDates = poll.candidateDates.filter((date) => choices[date] === 'first')
  const secondChoiceDates = poll.candidateDates.filter((date) => choices[date] === 'second')
  const nothingChosen = firstChoiceDates.length === 0 && secondChoiceDates.length === 0
  const complete = participantName.trim() !== '' && pin.length === 4

  async function submit(event: FormEvent) {
    event.preventDefault()
    setSubmitting(true)
    setErrorMessage('')
    try {
      await submitBallot(poll.id, { participantName, pin, firstChoiceDates, secondChoiceDates })
      setSubmitted(true)
    } catch (error) {
      setErrorMessage((error as Error).message)
    } finally {
      setSubmitting(false)
    }
  }

  if (submitted) {
    return (
      <>
        <h1>응답을 제출했어요</h1>
        {nothingChosen && <p>모두 불가로 제출했어요.</p>}
        {firstChoiceDates.length > 0 && <p>1순위: {firstChoiceDates.map(formatDate).join(', ')}</p>}
        {secondChoiceDates.length > 0 && <p>2순위: {secondChoiceDates.map(formatDate).join(', ')}</p>}
        <Link to={`/polls/${poll.id}/result`} className="secondary">
          결과 보기
        </Link>
      </>
    )
  }

  return (
    <form onSubmit={submit}>
      <fieldset disabled={submitting}>
        <header>
          <h1>{poll.title}</h1>
          {poll.description && <p className="description">{poll.description}</p>}
        </header>
        <section aria-label="날짜 고르기">
          <div className="section-header">가능한 날짜를 골라 주세요</div>
          <DateChoices dates={poll.candidateDates} choices={choices} onChange={setChoices} />
        </section>
        <label>
          이름
          <input value={participantName} onChange={(event) => setParticipantName(event.target.value)} />
        </label>
        <PinInput value={pin} onChange={setPin} hint="응답을 수정할 때 필요해요. 잊어버리면 찾을 수 없어요." />
        {nothingChosen && <p className="notice">고른 날짜가 없어요. 모두 불가로 제출돼요.</p>}
        {errorMessage && (
          <p role="alert" className="error">
            {errorMessage}
          </p>
        )}
        <button type="submit" className="primary" disabled={!complete}>
          제출하기
        </button>
        <Link to={`/polls/${poll.id}/result`} className="secondary">
          결과 보기
        </Link>
      </fieldset>
    </form>
  )
}
