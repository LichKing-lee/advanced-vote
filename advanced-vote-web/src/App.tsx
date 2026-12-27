import { Route, Routes } from 'react-router'
import BallotPage from './pages/BallotPage'
import CreatePollPage from './pages/CreatePollPage'
import EditBallotPage from './pages/EditBallotPage'
import EditPollPage from './pages/EditPollPage'
import PollResultPage from './pages/PollResultPage'

export default function App() {
  return (
    <main>
      <Routes>
        <Route path="/" element={<CreatePollPage />} />
        <Route path="/polls/:id" element={<BallotPage />} />
        <Route path="/polls/:id/edit" element={<EditPollPage />} />
        <Route path="/polls/:id/ballots/edit" element={<EditBallotPage />} />
        <Route path="/polls/:id/result" element={<PollResultPage />} />
        <Route path="*" element={<h1>페이지를 찾을 수 없습니다.</h1>} />
      </Routes>
    </main>
  )
}
