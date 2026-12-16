import { useState } from 'react'
import { Navigate, useNavigate } from 'react-router-dom'
import { api } from '../api.js'
import { useToast } from '../components/Toast.jsx'
import { useAuth } from '../context/AuthContext.jsx'
import { CATEGORIES, DISTRICTS } from '../utils.js'

// Master mode in the same account: create a master profile
function BecomeMasterPage() {
  const { user, refreshUser, setView } = useAuth()
  const navigate = useNavigate()
  const showToast = useToast()
  const [form, setForm] = useState({ category: 'HAIR', city: 'Almaty', district: '', address: '', bio: '' })
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  if (user.masterMode) {
    return <Navigate to="/master/dashboard" replace />
  }

  function change(name, value) {
    setForm({ ...form, [name]: value })
  }

  async function submit(event) {
    event.preventDefault()
    setError('')
    setBusy(true)
    try {
      await api.createMasterProfile(form)
      await refreshUser()
      setView('master')
      showToast('Master mode is on. Add your services and working hours.')
      navigate('/master/services')
    } catch (e) {
      setError(e.message)
      setBusy(false)
    }
  }

  return (
    <form className="card auth auth-wide" onSubmit={submit}>
      <h1 className="auth-title">Work as a master</h1>
      <p className="muted small auth-sub">
        Your account stays the same: you can still book other masters. Switch between modes in the account menu.
      </p>
      {error && <p className="form-error">{error}</p>}
      <div className="field">
        <label>What do you do?</label>
        <div className="chips chips-tight">
          {CATEGORIES.map((c) => (
            <button type="button" key={c.value} className={'chip' + (form.category === c.value ? ' on' : '')}
                    onClick={() => change('category', c.value)}>
              {c.title}
            </button>
          ))}
        </div>
      </div>
      <div className="form-grid">
        <div className="field">
          <label htmlFor="city">City</label>
          <input id="city" className="input" value={form.city} onChange={(e) => change('city', e.target.value)} required />
        </div>
        <div className="field">
          <label htmlFor="district">District</label>
          <select id="district" className="input" value={form.district} onChange={(e) => change('district', e.target.value)} required>
            <option value="">Choose a district</option>
            {DISTRICTS.map((d) => <option key={d} value={d}>{d}</option>)}
          </select>
        </div>
      </div>
      <div className="field">
        <label htmlFor="address">Studio address (optional)</label>
        <input id="address" className="input" placeholder="Abay Ave 52" value={form.address}
               onChange={(e) => change('address', e.target.value)} />
      </div>
      <div className="field">
        <label htmlFor="bio">About you (optional)</label>
        <textarea id="bio" className="input" rows={3} maxLength={1000} placeholder="Colouring, haircuts and styling. Appointments only."
                  value={form.bio} onChange={(e) => change('bio', e.target.value)} />
      </div>
      <button type="submit" className="btn btn-primary btn-block" disabled={busy}>
        {busy ? 'Saving...' : 'Turn on master mode'}
      </button>
      <p className="muted small auth-foot">Working hours are set to Mon-Sat 10:00-19:00. You can change them later.</p>
    </form>
  )
}

export default BecomeMasterPage
