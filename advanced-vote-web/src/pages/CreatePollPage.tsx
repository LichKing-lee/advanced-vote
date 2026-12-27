import { useState, type FormEvent } from 'react'
import { createPoll } from '../api'
import Calendar from '../components/Calendar'

export default function CreatePollPage() {
  const [title, setTitle] = useState('')
  const [description, setDescription] = useState('')
  const [candidateDates, setCandidateDates] = useState<string[]>([])
  const [pin, setPin] = useState('')
  const [submitting, setSubmitting] = useState(false)
  const [errorMessage, setErrorMessage] = useState('')
  const [pollId, setPollId] = useState('')

  const complete = title.trim() !== '' && candidateDates.length > 0 && pin.length === 4

  async function submit(event: FormEvent) {
    event.preventDefault()
    setSubmitting(true)
    setErrorMessage('')
    try {
      const poll = await createPoll({ title, description, pin, candidateDates })
      setPollId(poll.id)
    } catch (error) {
      setErrorMessage((error as Error).message)
    } finally {
      setSubmitting(false)
    }
  }

  if (pollId) {
    return <CreatedPoll link={`${window.location.origin}/polls/${pollId}`} />
  }

  return (
    <form onSubmit={submit}>
      <h1>투표 만들기</h1>
      <label>
        제목
        <input value={title} onChange={(event) => setTitle(event.target.value)} />
      </label>
      <label>
        설명 (선택)
        <textarea rows={3} value={description} onChange={(event) => setDescription(event.target.value)} />
      </label>
      <section aria-label="후보 날짜">
        <div className="section-header">
          <span>후보 날짜</span>
          <span>{candidateDates.length}개 선택</span>
        </div>
        <Calendar selectedDates={candidateDates} onChange={setCandidateDates} />
      </section>
      <label>
        PIN (숫자 4자리)
        <input inputMode="numeric" autoComplete="off" value={pin} onChange={(event) => setPin(event.target.value.replace(/\D/g, '').slice(0, 4))} />
        <small>수정하거나 삭제할 때 필요해요. 잊어버리면 찾을 수 없어요.</small>
      </label>
      {errorMessage && (
        <p role="alert" className="error">
          {errorMessage}
        </p>
      )}
      <button type="submit" className="primary" disabled={!complete || submitting}>
        투표 만들기
      </button>
    </form>
  )
}

function CreatedPoll({ link }: { link: string }) {
  const [copyMessage, setCopyMessage] = useState('')

  async function copy() {
    try {
      await navigator.clipboard.writeText(link)
      setCopyMessage('링크를 복사했어요.')
    } catch {
      setCopyMessage('복사하지 못했어요. 링크를 직접 선택해 복사해 주세요.')
    }
  }

  return (
    <>
      <h1>투표를 만들었어요</h1>
      <label>
        이 링크를 참여할 사람에게 보내 주세요.
        <input readOnly value={link} onFocus={(event) => event.target.select()} />
      </label>
      <button type="button" className="primary" onClick={copy}>
        링크 복사
      </button>
      <p role="status">{copyMessage}</p>
    </>
  )
}
