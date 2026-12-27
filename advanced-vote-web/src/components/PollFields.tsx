import Calendar from './Calendar'

export type PollContent = {
  title: string
  description: string
  candidateDates: string[]
}

type Props = {
  value: PollContent
  lockedDates?: string[]
  onChange: (value: PollContent) => void
}

export default function PollFields({ value, lockedDates = [], onChange }: Props) {
  const { title, description, candidateDates } = value

  return (
    <>
      <label>
        제목
        <input value={title} onChange={(event) => onChange({ ...value, title: event.target.value })} />
      </label>
      <label>
        설명 (선택)
        <textarea rows={3} value={description} onChange={(event) => onChange({ ...value, description: event.target.value })} />
      </label>
      <section aria-label="후보 날짜">
        <div className="section-header">
          <span>후보 날짜</span>
          <span>{candidateDates.length}개 선택</span>
        </div>
        <Calendar selectedDates={candidateDates} lockedDates={lockedDates} onChange={(dates) => onChange({ ...value, candidateDates: dates })} />
        {lockedDates.length > 0 && <small>응답에서 고른 날짜는 뺄 수 없어요.</small>}
      </section>
    </>
  )
}
