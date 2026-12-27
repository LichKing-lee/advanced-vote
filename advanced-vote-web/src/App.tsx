import { Route, Routes } from 'react-router'
import CreatePollPage from './pages/CreatePollPage'

export default function App() {
  return (
    <main>
      <Routes>
        <Route path="/" element={<CreatePollPage />} />
        <Route path="*" element={<h1>페이지를 찾을 수 없습니다.</h1>} />
      </Routes>
    </main>
  )
}
