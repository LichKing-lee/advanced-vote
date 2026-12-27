import { useState } from 'react'
import MonthGrid, { toDateString } from './MonthGrid'

type Props = {
  selectedDates: string[]
  lockedDates: string[]
  onChange: (dates: string[]) => void
}

export default function Calendar({ selectedDates, lockedDates, onChange }: Props) {
  const now = new Date()
  const today = toDateString(now.getFullYear(), now.getMonth() + 1, now.getDate())
  const [firstDay, setFirstDay] = useState(() => {
    const [year, month] = (selectedDates.find((date) => date >= today) ?? today).split('-').map(Number)
    return new Date(year, month - 1, 1)
  })
  const year = firstDay.getFullYear()
  const month = firstDay.getMonth() + 1

  function toggle(date: string) {
    onChange(selectedDates.includes(date) ? selectedDates.filter((selected) => selected !== date) : [...selectedDates, date].sort())
  }

  return (
    <div className="calendar">
      <div className="calendar-header">
        <button type="button" aria-label="이전 달" disabled={firstDay <= now} onClick={() => setFirstDay(new Date(year, month - 2, 1))}>
          ‹
        </button>
        <strong aria-live="polite">
          {year}년 {month}월
        </strong>
        <button type="button" aria-label="다음 달" onClick={() => setFirstDay(new Date(year, month, 1))}>
          ›
        </button>
      </div>
      <MonthGrid
        year={year}
        month={month}
        renderDate={(date, day) => (
          <button type="button" aria-label={`${month}월 ${day}일`} aria-pressed={selectedDates.includes(date)} disabled={date < today || lockedDates.includes(date)} onClick={() => toggle(date)}>
            {day}
            {lockedDates.includes(date) && <small>응답</small>}
          </button>
        )}
      />
    </div>
  )
}
