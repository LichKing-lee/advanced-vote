type Props = {
  value: string
  onChange: (pin: string) => void
  hint: string
}

export default function PinInput({ value, onChange, hint }: Props) {
  return (
    <label>
      PIN (숫자 4자리)
      <input inputMode="numeric" autoComplete="off" value={value} onChange={(event) => onChange(event.target.value.replace(/\D/g, '').slice(0, 4))} />
      <small>{hint}</small>
    </label>
  )
}
