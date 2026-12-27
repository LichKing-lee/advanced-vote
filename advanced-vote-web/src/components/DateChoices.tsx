import { useState } from 'react'
import MonthGrid from './MonthGrid'

export type Choice = 'first' | 'second'

const LABELS: Record<Choice, string> = { first: '1순위', second: '2순위' }

type Props = {
  dates: string[]
  choices: Record<string, Choice>
  onChange: (choices: Record<string, Choice>) => void
}

export default function DateChoices({ dates, choices, onChange }: Props) {
  const [selectedChoice, setSelectedChoice] = useState<Choice>('first')
  const months = [...new Set(dates.map((date) => date.slice(0, 7)))]

  function toggle(date: string) {
    const { [date]: currentChoice, ...otherChoices } = choices
    onChange(currentChoice === selectedChoice ? otherChoices : { ...otherChoices, [date]: selectedChoice })
  }

  return (
    <div className="date-choices">
      <div role="radiogroup" aria-label="순위" className="choice-options">
        <label className="first">
          <input type="radio" name="choice" checked={selectedChoice === 'first'} onChange={() => setSelectedChoice('first')} />
          {LABELS.first}
          <small>가능해요</small>
        </label>
        <label className="second">
          <input type="radio" name="choice" checked={selectedChoice === 'second'} onChange={() => setSelectedChoice('second')} />
          {LABELS.second}
          <small>조정하면 가능해요</small>
        </label>
      </div>
      {months.map((yearMonth) => {
        const [year, month] = yearMonth.split('-').map(Number)
        return (
          <div key={yearMonth} className="calendar">
            <strong className="calendar-title">
              {year}년 {month}월
            </strong>
            <MonthGrid
              year={year}
              month={month}
              renderDate={(date, day) => {
                if (!dates.includes(date)) {
                  return (
                    <button type="button" disabled>
                      {day}
                    </button>
                  )
                }
                const label = choices[date] && LABELS[choices[date]]
                return (
                  <button type="button" className={`candidate ${choices[date] ?? ''}`} aria-label={`${formatDate(date)} ${label ?? '불가'}`} onClick={() => toggle(date)}>
                    {day}
                    {label && <small>{label}</small>}
                  </button>
                )
              }}
            />
          </div>
        )
      })}
    </div>
  )
}

export function formatDate(date: string) {
  const [year, month, day] = date.split('-').map(Number)
  return new Date(year, month - 1, day).toLocaleDateString('ko-KR', { month: 'long', day: 'numeric', weekday: 'short' })
}
