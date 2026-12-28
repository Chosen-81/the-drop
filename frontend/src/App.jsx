import { useEffect, useState } from 'react'
import Account from './Account.jsx'
import Upload from './Upload.jsx'

export default function App() {
  const [stories, setStories] = useState([])

  const loadStories = () =>
    fetch('/stories').then(res => res.json()).then(setStories)

    useEffect(() => { loadStories() }, [])

  return (
    <main>
      <h1>The Drop</h1>
      <Account />
      <Upload onDone={loadStories} />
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