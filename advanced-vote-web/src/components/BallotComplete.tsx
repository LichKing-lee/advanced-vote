import { Link } from 'react-router'
import { formatDate } from '../date'

type Props = {
  title: string
  pollId: string
  firstChoiceDates: string[]
  secondChoiceDates: string[]
}

export default function BallotComplete({ title, pollId, firstChoiceDates, secondChoiceDates }: Props) {
  return (
    <>
      <h1>{title}</h1>
      {firstChoiceDates.length === 0 && secondChoiceDates.length === 0 && <p>모두 불가로 제출했어요.</p>}
      {firstChoiceDates.length > 0 && <p>1순위: {firstChoiceDates.map(formatDate).join(', ')}</p>}
      {secondChoiceDates.length > 0 && <p>2순위: {secondChoiceDates.map(formatDate).join(', ')}</p>}
      <Link to={`/polls/${pollId}/result`} className="secondary">
        결과 보기
      </Link>
    </>
  )
}
