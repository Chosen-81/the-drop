import { useEffect, useState } from 'react'
import Account from './Account.jsx'

export default function App() {
  const [stories, setStories] = useState([])

  useEffect(() => {
    fetch('/stories')
      .then(res => res.json())
      .then(data => setStories(data))
  }, [])

  return (
    <main>
      <h1>The Drop</h1>
      <Account />
      {stories.map(s => (
        <article key={s.id}>
          <h2>{s.headline}</h2>
          <p>{s.section} · by {s.author}</p>
          <p>{s.note}</p>
          <a href={`/stories/${s.id}/download`}>Download</a>
        </article>
      ))}
    </main>
  )
}