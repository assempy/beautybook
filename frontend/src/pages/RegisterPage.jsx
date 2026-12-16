import { useState } from 'react'
import { Link, Navigate, useNavigate, useSearchParams } from 'react-router-dom'
import { useAuth } from '../context/AuthContext.jsx'

// Screen 2: one account with an option to also work as a master
function RegisterPage() {
  const { user, register } = useAuth()
  const [params] = useSearchParams()
  const navigate = useNavigate()
  const redirect = params.get('redirect')
  const [form, setForm] = useState({
    fullName: '',
    phone: '',
    password: '',
    confirmPassword: '',
    wantsMaster: params.get('master') === '1'
  })
  const [error, setError] = useState('')
  const [fieldErrors, setFieldErrors] = useState({})
  const [busy, setBusy] = useState(false)

  if (user) {
    return <Navigate to="/" replace />
  }

  function change(name, value) {
    setForm({ ...form, [name]: value })
  }

  async function submit(event) {
    event.preventDefault()
    setError('')
    setFieldErrors({})
    if (form.password !== form.confirmPassword) {
      setFieldErrors({ confirmPassword: 'Passwords do not match' })
      return
    }
    setBusy(true)
    try {
      await register(form)
      navigate(form.wantsMaster ? '/become-master' : redirect || '/', { replace: true })
    } catch (e) {
      setError(e.message)
      setFieldErrors(e.fieldErrors || {})
      setBusy(false)
    }
  }

  return (
    <form className="card auth" onSubmit={submit}>
      <h1 className="auth-title">Create account</h1>
      <p className="muted small auth-sub">One account for booking and for working as a master</p>
      {error && <p className="form-error">{error}</p>}
      <div className="field">
        <label htmlFor="fullName">Full name</label>
        <input id="fullName" className={'input' + (fieldErrors.fullName ? ' invalid' : '')} placeholder="Assem Makhatova"
               value={form.fullName} onChange={(e) => change('fullName', e.target.value)} required />
      </div>
      <div className="field">
        <label htmlFor="phone">Phone number</label>
        <input id="phone" className={'input' + (fieldErrors.phone ? ' invalid' : '')} placeholder="+7 701 234 56 78"
               value={form.phone} onChange={(e) => change('phone', e.target.value)} required />
      </div>
      <div className="field">
        <label htmlFor="password">Password</label>
        <input id="password" type="password" className={'input' + (fieldErrors.password ? ' invalid' : '')}
               placeholder="At least 6 characters" value={form.password}
               onChange={(e) => change('password', e.target.value)} required />
      </div>
      <div className="field">
        <label htmlFor="confirmPassword">Confirm password</label>
        <input id="confirmPassword" type="password" className={'input' + (fieldErrors.confirmPassword ? ' invalid' : '')}
               placeholder="Repeat the password" value={form.confirmPassword}
               onChange={(e) => change('confirmPassword', e.target.value)} required />
        {fieldErrors.confirmPassword && <p className="field-error">{fieldErrors.confirmPassword}</p>}
      </div>
      <label className="check">
        <input type="checkbox" checked={form.wantsMaster} onChange={(e) => change('wantsMaster', e.target.checked)} />
        <span className="box" /> I also want to work as a master
      </label>
      <button type="submit" className="btn btn-primary btn-block" disabled={busy}>
        {busy ? 'Creating...' : 'Create account'}
      </button>
      <p className="small auth-foot">
        Already have an account? <Link to="/login" className="link">Log in</Link>
      </p>
    </form>
  )
}

export default RegisterPage
