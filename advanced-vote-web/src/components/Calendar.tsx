import { useState } from 'react'

const WEEKDAYS = ['일', '월', '화', '수', '목', '금', '토']

type Props = {
  selectedDates: string[]
  onChange: (dates: string[]) => void
}

export default function Calendar({ selectedDates, onChange }: Props) {
  const now = new Date()
  const today = formatDate(now)
  const [firstDay, setFirstDay] = useState(new Date(now.getFullYear(), now.getMonth(), 1))
  const year = firstDay.getFullYear()
  const month = firstDay.getMonth()
  const lastDate = new Date(year, month + 1, 0).getDate()
  const dates = Array.from({ length: lastDate }, (_, index) => formatDate(new Date(year, month, index + 1)))

  function toggle(date: string) {
    onChange(selectedDates.includes(date) ? selectedDates.filter((selected) => selected !== date) : [...selectedDates, date].sort())
  }

  return (
    <div className="calendar">
      <div className="calendar-header">
        <button type="button" aria-label="이전 달" disabled={firstDay <= now} onClick={() => setFirstDay(new Date(year, month - 1, 1))}>
          ‹
        </button>
        <strong aria-live="polite">
          {year}년 {month + 1}월
        </strong>
        <button type="button" aria-label="다음 달" onClick={() => setFirstDay(new Date(year, month + 1, 1))}>
          ›
        </button>
      </div>
      <div className="calendar-grid">
        {WEEKDAYS.map((weekday) => (
          <span key={weekday} className="calendar-weekday">
            {weekday}
          </span>
        ))}
        {dates.map((date, index) => (
          <button
            key={date}
            type="button"
            style={index === 0 ? { gridColumnStart: firstDay.getDay() + 1 } : undefined}
            aria-label={`${month + 1}월 ${index + 1}일`}
            aria-pressed={selectedDates.includes(date)}
            disabled={date < today}
            onClick={() => toggle(date)}
          >
            {index + 1}
          </button>
        ))}
      </div>
    </div>
  )
}

function formatDate(date: Date) {
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${date.getFullYear()}-${month}-${day}`
}
