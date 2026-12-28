import { useEffect, useState } from 'react'

export default function Account() {
  const [user, setUser] = useState('Not logged in')
  const [message, setMessage] = useState('')

  const checkUser = () => fetch('/me').then(res => res.text()).then(setUser)
  useEffect(() => { checkUser() }, [])

  async function submit(e) {
    e.preventDefault() // stop the page reloading
    const action = e.nativeEvent.submitter.value // signup or login
    const body = new URLSearchParams(new FormData(e.target))
    const res = await fetch('/' + action, { method: 'POST', body })
    setMessage(res.ok ? 'Success: ' + action : 'Failed: ' + action)
    checkUser()
  }

  async function logout() {
    await fetch('/logout', { method: 'POST' })
    setMessage('')
    checkUser()
  }

  if (user !== 'Not logged in') {
    return <p>Hello, {user} <button onClick={logout}>Log out</button></p>
  }

  return (
    <form onSubmit={submit}>
      <input name="username" placeholder="Username" required />
      <input name="password" type="password" placeholder="Password (8+)" required />
      <button value="login">Log in</button>
      <button value="signup">Sign up</button>
      <p>{message}</p>
    </form>
  )
}