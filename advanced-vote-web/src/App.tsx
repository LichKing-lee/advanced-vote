import { Route, Routes } from 'react-router'

export default function App() {
  return (
    <main>
      <Routes>
        <Route path="/" element={<h1>날짜 투표</h1>} />
        <Route path="*" element={<h1>페이지를 찾을 수 없습니다.</h1>} />
      </Routes>
    </main>
  )
}
