import { useEffect, useState, type FormEvent } from 'react'
import { Link, useParams } from 'react-router'
import { editPoll, getPoll, getPollResult, type Poll } from '../api'
import PinInput from '../components/PinInput'
import PollFields, { type PollContent } from '../components/PollFields'

export default function EditPollPage() {
  const id = useParams().id!
  const [loaded, setLoaded] = useState<{ poll: Poll; chosenDates: string[] }>()
  const [loadError, setLoadError] = useState('')

  useEffect(() => {
    Promise.all([getPoll(id), getPollResult(id)])
      .then(([poll, { dates }]) => setLoaded({ poll, chosenDates: dates.filter(({ availableCount }) => availableCount > 0).map(({ date }) => date) }))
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
  return <EditPollForm poll={loaded.poll} chosenDates={loaded.chosenDates} />
}

function EditPollForm({ poll, chosenDates }: { poll: Poll; chosenDates: string[] }) {
  const [content, setContent] = useState<PollContent>({
    title: poll.title,
    description: poll.description ?? '',
    candidateDates: poll.candidateDates,
  })
  const [pin, setPin] = useState('')
  const [submitting, setSubmitting] = useState(false)
  const [errorMessage, setErrorMessage] = useState('')
  const [edited, setEdited] = useState(false)

  const complete = content.title.trim() !== '' && content.candidateDates.length > 0 && pin.length === 4

  async function submit(event: FormEvent) {
    event.preventDefault()
    setSubmitting(true)
    setErrorMessage('')
    try {
      await editPoll(poll.id, { ...content, pin })
      setEdited(true)
    } catch (error) {
      setErrorMessage((error as Error).message)
    } finally {
      setSubmitting(false)
    }
  }

  if (edited) {
    return (
      <>
        <h1>투표를 수정했어요</h1>
        <Link to={`/polls/${poll.id}/result`} className="secondary">
          결과 보기
        </Link>
      </>
    )
  }

  return (
    <form onSubmit={submit}>
      <fieldset disabled={submitting}>
        <h1>투표 관리</h1>
        <PollFields value={content} lockedDates={chosenDates} onChange={setContent} />
        <PinInput value={pin} onChange={setPin} hint="투표를 만들 때 정한 PIN이에요." />
        {errorMessage && (
          <p role="alert" className="error">
            {errorMessage}
          </p>
        )}
        <button type="submit" className="primary" disabled={!complete}>
          수정하기
        </button>
      </fieldset>
    </form>
  )
}
