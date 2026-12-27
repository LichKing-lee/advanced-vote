import { Fragment, type ReactNode } from 'react'

const WEEKDAYS = ['일', '월', '화', '수', '목', '금', '토']

type Props = {
  year: number
  month: number
  renderDate: (date: string, day: number) => ReactNode
}

export default function MonthGrid({ year, month, renderDate }: Props) {
  const firstWeekday = new Date(year, month - 1, 1).getDay()
  const lastDay = new Date(year, month, 0).getDate()

  return (
    <div className="calendar-grid">
      {WEEKDAYS.map((weekday) => (
        <span key={weekday} className="calendar-weekday">
          {weekday}
        </span>
      ))}
      {firstWeekday > 0 && <span style={{ gridColumn: `span ${firstWeekday}` }} />}
      {Array.from({ length: lastDay }, (_, index) => {
        const date = toDateString(year, month, index + 1)
        return <Fragment key={date}>{renderDate(date, index + 1)}</Fragment>
      })}
    </div>
  )
}

export function toDateString(year: number, month: number, day: number) {
  return `${year}-${String(month).padStart(2, '0')}-${String(day).padStart(2, '0')}`
}
