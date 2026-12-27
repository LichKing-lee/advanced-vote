import { useEffect, useState, type FormEvent } from 'react'
import { Link, useParams } from 'react-router'
import { deletePoll, editPoll, getPoll, getPollResult, type Poll, type PollResult } from '../api'
import PinInput from '../components/PinInput'
import PollFields, { type PollContent } from '../components/PollFields'

export default function EditPollPage() {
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
  return <EditPollForm poll={loaded.poll} result={loaded.result} />
}

function EditPollForm({ poll, result }: { poll: Poll; result: PollResult }) {
  const [content, setContent] = useState<PollContent>({
    title: poll.title,
    description: poll.description ?? '',
    candidateDates: poll.candidateDates,
  })
  const [pin, setPin] = useState('')
  const [submitting, setSubmitting] = useState(false)
  const [errorMessage, setErrorMessage] = useState('')
  const [edited, setEdited] = useState(false)
  const [confirmingDelete, setConfirmingDelete] = useState(false)
  const [deleted, setDeleted] = useState(false)

  const chosenDates = result.dates.filter(({ availableCount }) => availableCount > 0).map(({ date }) => date)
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

  async function remove() {
    setSubmitting(true)
    setErrorMessage('')
    try {
      await deletePoll(poll.id, pin)
      setDeleted(true)
    } catch (error) {
      setErrorMessage((error as Error).message)
    } finally {
      setSubmitting(false)
    }
  }

  if (deleted) {
    return (
      <>
        <h1>투표를 삭제했어요</h1>
        <Link to="/" className="secondary">
          새 투표 만들기
        </Link>
      </>
    )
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
        {confirmingDelete ? (
          <section aria-label="투표 삭제 확인" className="delete-confirm">
            <strong>
              {result.participantCount > 0 ? `투표와 응답 ${result.participantCount}개가 함께 지워지고,` : '투표가 지워지고,'} 되돌릴 수 없어요.
            </strong>
            {pin.length !== 4 && <small>위에 PIN을 입력하면 삭제할 수 있어요.</small>}
            <div className="delete-actions">
              <button type="button" onClick={() => setConfirmingDelete(false)}>
                취소
              </button>
              <button type="button" className="danger" disabled={pin.length !== 4} onClick={remove}>
                삭제하기
              </button>
            </div>
          </section>
        ) : (
          <>
            <button type="submit" className="primary" disabled={!complete}>
              수정하기
            </button>
            <button type="button" className="delete-button" onClick={() => setConfirmingDelete(true)}>
              투표 삭제
            </button>
          </>
        )}
      </fieldset>
    </form>
  )
}
