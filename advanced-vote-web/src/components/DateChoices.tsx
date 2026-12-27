export type Choice = 'first' | 'second' | 'none'

const OPTIONS: { value: Choice; label: string }[] = [
  { value: 'first', label: '1순위' },
  { value: 'second', label: '2순위' },
  { value: 'none', label: '불가' },
]

type Props = {
  dates: string[]
  choices: Record<string, Choice>
  onChange: (choices: Record<string, Choice>) => void
}

export default function DateChoices({ dates, choices, onChange }: Props) {
  return dates.map((date) => (
    <div key={date} role="radiogroup" aria-label={formatDate(date)} className="date-choice">
      <span>{formatDate(date)}</span>
      <div className="date-choice-options">
        {OPTIONS.map(({ value, label }) => (
          <label key={value} className={value}>
            <input type="radio" name={date} checked={(choices[date] ?? 'none') === value} onChange={() => onChange({ ...choices, [date]: value })} />
            {label}
          </label>
        ))}
      </div>
    </div>
  ))
}

export function formatDate(date: string) {
  const [year, month, day] = date.split('-').map(Number)
  return new Date(year, month - 1, day).toLocaleDateString('ko-KR', { month: 'long', day: 'numeric', weekday: 'short' })
}
