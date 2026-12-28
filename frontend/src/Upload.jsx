import { useState } from 'react'

export default function Upload({ onDone }) {
  const [message, setMessage] = useState('')

  async function submit(e) {
    e.preventDefault()
    const form = e.target
    const res = await fetch('/stories', { method: 'POST', body: new FormData(form) })
    if (res.ok) {
      setMessage('Published!')
      form.reset()
      onDone()
    } else if (res.status === 401) {
      setMessage('Log in first')
    } else {
      setMessage('Failed: PDF or image only, under 10 MB')
    }
  }

  return (
    <form onSubmit={submit}>
      <input name="headline" placeholder="Headline" maxLength="255" required />
      <input name="note" placeholder="Short note" maxLength="255" />
      <select name="section">
        <option>Notes</option>
        <option>Photos</option>
        <option>Misc</option>
      </select>
      <select name="hours">
        <option value="1">1 hour</option>
        <option value="24">24 hours</option>
        <option value="72">3 days</option>
        <option value="168">7 days</option>
      </select>
      <input name="file" type="file" accept=".pdf,.png,.jpg,.jpeg" required />
      <button>Publish</button>
      <p>{message}</p>
    </form>
  )
}