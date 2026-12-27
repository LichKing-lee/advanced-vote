import { useEffect, useState, type FormEvent } from 'react'
import { Link, useParams } from 'react-router'
import { editBallot, getPoll, getPollResult, type Participant, type Poll } from '../api'
import BallotComplete from '../components/BallotComplete'
import DateChoices, { type Choice } from '../components/DateChoices'
import PinInput from '../components/PinInput'

export default function EditBallotPage() {
  const id = useParams().id!
  const [loaded, setLoaded] = useState<{ poll: Poll; participants: Participant[] }>()
  const [loadError, setLoadError] = useState('')
  const [participant, setParticipant] = useState<Participant>()

  useEffect(() => {
    Promise.all([getPoll(id), getPollResult(id)])
      .then(([poll, { participants }]) => setLoaded({ poll, participants }))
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

  const { poll, participants } = loaded
  if (participant) {
    return <EditBallotForm poll={poll} participant={participant} onCancel={() => setParticipant(undefined)} />
  }
  return (
    <div className="stack">
      <h1>{poll.title}</h1>
      {participants.length === 0 ? (
        <p>아직 응답이 없어요.</p>
      ) : (
        <section aria-label="이름 고르기">
          <div className="section-header">누구의 응답을 수정할까요?</div>
          <div className="participants">
            {participants.map((candidate) => (
              <button key={candidate.name} type="button" onClick={() => setParticipant(candidate)}>
                {candidate.name}
              </button>
            ))}
          </div>
        </section>
      )}
      <Link to={`/polls/${id}`} className="secondary">
        투표하러 가기
      </Link>
    </div>
  )
}

type EditBallotFormProps = {
  poll: Poll
  participant: Participant
  onCancel: () => void
}

function EditBallotForm({ poll, participant, onCancel }: EditBallotFormProps) {
  const [choices, setChoices] = useState(() => toChoices(participant))
  const [pin, setPin] = useState('')
  const [submitting, setSubmitting] = useState(false)
  const [errorMessage, setErrorMessage] = useState('')
  const [edited, setEdited] = useState(false)

  const firstChoiceDates = poll.candidateDates.filter((date) => choices[date] === 'first')
  const secondChoiceDates = poll.candidateDates.filter((date) => choices[date] === 'second')
  const nothingChosen = firstChoiceDates.length === 0 && secondChoiceDates.length === 0

  async function submit(event: FormEvent) {
    event.preventDefault()
    setSubmitting(true)
    setErrorMessage('')
    try {
      await editBallot(poll.id, { participantName: participant.name, pin, firstChoiceDates, secondChoiceDates })
      setEdited(true)
    } catch (error) {
      setErrorMessage((error as Error).message)
    } finally {
      setSubmitting(false)
    }
  }

  if (edited) {
    return <BallotComplete title="응답을 수정했어요" pollId={poll.id} firstChoiceDates={firstChoiceDates} secondChoiceDates={secondChoiceDates} />
  }

  return (
    <form onSubmit={submit}>
      <fieldset disabled={submitting}>
        <h1>{poll.title}</h1>
        <div className="editing-participant">
          <strong>{participant.name}님의 응답</strong>
          <button type="button" onClick={onCancel}>
            다른 이름
          </button>
        </div>
        <section aria-label="날짜 고르기">
          <div className="section-header">가능한 날짜를 골라 주세요</div>
          <DateChoices dates={poll.candidateDates} choices={choices} onChange={setChoices} />
        </section>
        <PinInput value={pin} onChange={setPin} hint="응답을 제출할 때 정한 PIN이에요." />
        {nothingChosen && <p className="notice">고른 날짜가 없어요. 모두 불가로 제출돼요.</p>}
        {errorMessage && (
          <p role="alert" className="error">
            {errorMessage}
          </p>
        )}
        <button type="submit" className="primary" disabled={pin.length !== 4}>
          수정하기
        </button>
      </fieldset>
    </form>
  )
}

function toChoices({ firstChoiceDates, secondChoiceDates }: Participant): Record<string, Choice> {
  return Object.fromEntries([
    ...firstChoiceDates.map((date): [string, Choice] => [date, 'first']),
    ...secondChoiceDates.map((date): [string, Choice] => [date, 'second']),
  ])
}
