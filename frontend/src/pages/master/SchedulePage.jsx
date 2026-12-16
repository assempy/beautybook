import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { api } from '../../api.js'
import Loading from '../../components/Loading.jsx'
import { useToast } from '../../components/Toast.jsx'
import { formatDate, formatPrice, TIME_OPTIONS, todayIso, WEEK_DAYS } from '../../utils.js'

// Screen 7: working hours per day, days off and the list of services
function SchedulePage() {
  const showToast = useToast()
  const [days, setDays] = useState(null)
  const [services, setServices] = useState([])
  const [daysOff, setDaysOff] = useState([])
  const [newDate, setNewDate] = useState('')
  const [reason, setReason] = useState('')
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState('')

  useEffect(() => {
    api.getSchedule().then(setDays).catch((e) => setError(e.message))
    api.masterServices().then(setServices).catch(() => {})
    api.getDaysOff().then(setDaysOff).catch(() => {})
  }, [])

  function update(index, field, value) {
    setDays(days.map((d, i) => (i === index ? { ...d, [field]: value } : d)))
  }

  async function save() {
    setSaving(true)
    setError('')
    try {
      const saved = await api.saveSchedule(days)
      setDays(saved)
      showToast('Schedule saved')
    } catch (e) {
      setError(e.message)
    } finally {
      setSaving(false)
    }
  }

  async function addDayOff(event) {
    event.preventDefault()
    if (!newDate) return
    try {
      const created = await api.addDayOff({ date: newDate, reason })
      setDaysOff([...daysOff, created].sort((a, b) => a.date.localeCompare(b.date)))
      setNewDate('')
      setReason('')
      showToast('Day off added')
    } catch (e) {
      showToast(e.message, 'error')
    }
  }

  async function removeDayOff(id) {
    try {
      await api.deleteDayOff(id)
      setDaysOff(daysOff.filter((d) => d.id !== id))
    } catch (e) {
      showToast(e.message, 'error')
    }
  }

  if (!days) {
    return error ? <p className="form-error">{error}</p> : <Loading />
  }

  return (
    <>
      <h1>Working schedule</h1>
      {error && <p className="form-error">{error}</p>}
      <div className="cols cols-wide">
        <div>
          <div className="card week">
            {days.map((d, i) => (
              <div className="day" key={d.dayOfWeek}>
                <span className="day-name">{WEEK_DAYS[d.dayOfWeek]}</span>
                <button
                  type="button"
                  className={'toggle' + (d.dayOff ? '' : ' t-on')}
                  onClick={() => update(i, 'dayOff', !d.dayOff)}
                  aria-label={d.dayOff ? 'Make working day' : 'Make day off'}
                >
                  <span className="knob" />
                </button>
                {d.dayOff ? (
                  <span className="muted">Day off</span>
                ) : (
                  <>
                    <select className="tbox" value={d.startTime} onChange={(e) => update(i, 'startTime', e.target.value)}>
                      {TIME_OPTIONS.map((t) => <option key={t} value={t}>{t}</option>)}
                    </select>
                    <span className="muted">to</span>
                    <select className="tbox" value={d.endTime} onChange={(e) => update(i, 'endTime', e.target.value)}>
                      {TIME_OPTIONS.map((t) => <option key={t} value={t}>{t}</option>)}
                    </select>
                  </>
                )}
              </div>
            ))}
          </div>

          <div className="card week days-off">
            <h2>Days off and exceptions</h2>
            <p className="muted small">On these dates clients will not see free slots.</p>
            <form className="day-off-form" onSubmit={addDayOff}>
              <input type="date" className="input" min={todayIso()} value={newDate} onChange={(e) => setNewDate(e.target.value)} required />
              <input className="input" placeholder="Reason (optional)" maxLength={100} value={reason}
                     onChange={(e) => setReason(e.target.value)} />
              <button type="submit" className="btn btn-secondary">Add</button>
            </form>
            {daysOff.length === 0 && <p className="muted small">No days off planned</p>}
            {daysOff.map((d) => (
              <div className="day-off-item" key={d.id}>
                <span className="svc-name">{formatDate(d.date)}</span>
                <span className="muted small">{d.reason}</span>
                <button type="button" className="link-btn" onClick={() => removeDayOff(d.id)}>Remove</button>
              </div>
            ))}
          </div>
        </div>

        <div className="card side">
          <h2 className="side-title">Services</h2>
          {services.length === 0 && <p className="muted small">No services yet</p>}
          {services.map((s) => (
            <div className="card s-item" key={s.id}>
              <div className="svc-name">{s.name}</div>
              <div className="muted small">{s.durationMin} min, {formatPrice(s.priceKzt)}</div>
            </div>
          ))}
          <Link className="btn btn-secondary btn-block add" to="/master/services">Add service</Link>
          <button type="button" className="btn btn-primary btn-block" onClick={save} disabled={saving}>
            {saving ? 'Saving...' : 'Save changes'}
          </button>
        </div>
      </div>
    </>
  )
}

export default SchedulePage
