import { useState } from 'react'
import { Link, Navigate, useNavigate, useSearchParams } from 'react-router-dom'
import { useAuth } from '../context/AuthContext.jsx'

function LoginPage() {
  const { user, login } = useAuth()
  const [params] = useSearchParams()
  const navigate = useNavigate()
  const [phone, setPhone] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)
  const redirect = params.get('redirect')

  if (user) {
    return <Navigate to={redirect || '/'} replace />
  }

  async function submit(event) {
    event.preventDefault()
    setError('')
    setBusy(true)
    try {
      const logged = await login(phone, password)
      navigate(redirect || (logged.masterMode ? '/master/dashboard' : '/'), { replace: true })
    } catch (e) {
      setError(e.message)
      setBusy(false)
    }
  }

  return (
    <form className="card auth" onSubmit={submit}>
      <h1 className="auth-title">Log in</h1>
      <p className="muted small auth-sub">Welcome back to BeautyBook</p>
      {redirect && <p className="info-line small">Log in to continue your booking</p>}
      {error && <p className="form-error">{error}</p>}
      <div className="field">
        <label htmlFor="phone">Phone number</label>
        <input id="phone" className="input" placeholder="+7 701 234 56 78" value={phone}
               onChange={(e) => setPhone(e.target.value)} autoFocus required />
      </div>
      <div className="field">
        <label htmlFor="password">Password</label>
        <input id="password" className="input" type="password" placeholder="Your password" value={password}
               onChange={(e) => setPassword(e.target.value)} required />
      </div>
      <button type="submit" className="btn btn-primary btn-block login-btn" disabled={busy}>
        {busy ? 'Logging in...' : 'Log in'}
      </button>
      <p className="small auth-foot">
        No account yet?{' '}
        <Link to={'/register' + (redirect ? '?redirect=' + encodeURIComponent(redirect) : '')} className="link">
          Create account
        </Link>
      </p>
    </form>
  )
}

export default LoginPage
