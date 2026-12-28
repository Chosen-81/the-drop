import { useEffect, useState } from 'react'
import Account from './Account.jsx'
import Upload from './Upload.jsx'

function Story({ s, lead }) {
  return (
    <article className={lead ? 'lead' : ''}>
      <h2>{s.headline}</h2>
      <p className="byline">{s.section}, by {s.author}</p>
      <p>{s.note}</p>
      <a href={`/stories/${s.id}/download`}>Download</a>
      <p className="byline">Gone on {new Date(s.expiresAt).toLocaleString()}</p>
    </article>
  )
}

export default function App() {
  const [stories, setStories] = useState([])
  const loadStories = () =>
    fetch('/stories').then(res => res.json()).then(setStories)
  useEffect(() => { loadStories() }, [])

  //const [first, ...rest] = stories
  const popular = [...stories].sort((a, b) => b.downloadCount - a.downloadCount).slice(0, 5)

  return (
    <>
      <header>
        <h1>The Drop</h1>
        <p className="date">{new Date().toDateString()}</p>
      </header>
      <div className="page">
        <main>
          {stories.length === 0 && <p>No stories yet. Publish the first one.</p>}
          {stories.map(s => <Story key={s.id} s={s} />)}
        </main>
        <aside>
          <Account />
          <Upload onDone={loadStories} />
          <h3>Most downloaded</h3>
          <ol>{popular.map(s => <li key={s.id}>{s.headline} ({s.downloadCount})</li>)}</ol>
        </aside>
      </div>
    </>
  )
}