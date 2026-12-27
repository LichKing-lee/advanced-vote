import { useState, type FormEvent } from 'react'
import { createPoll } from '../api'
import PinInput from '../components/PinInput'
import PollFields, { type PollContent } from '../components/PollFields'

export default function CreatePollPage() {
  const [content, setContent] = useState<PollContent>({ title: '', description: '', candidateDates: [] })
  const [pin, setPin] = useState('')
  const [submitting, setSubmitting] = useState(false)
  const [errorMessage, setErrorMessage] = useState('')
  const [pollId, setPollId] = useState('')

  const complete = content.title.trim() !== '' && content.candidateDates.length > 0 && pin.length === 4

  async function submit(event: FormEvent) {
    event.preventDefault()
    setSubmitting(true)
    setErrorMessage('')
    try {
      const poll = await createPoll({ ...content, pin })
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
      <PollFields value={content} onChange={setContent} />
      <PinInput value={pin} onChange={setPin} hint="수정하거나 삭제할 때 필요해요. 잊어버리면 찾을 수 없어요." />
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
