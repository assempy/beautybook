import { useEffect, useState } from 'react'
import { Link, Navigate, useNavigate } from 'react-router-dom'
import { api } from '../api.js'
import Loading from '../components/Loading.jsx'
import { useToast } from '../components/Toast.jsx'
import { clearPendingBooking, formatLongDateTime, formatPrice, readPendingBooking } from '../utils.js'

// Screen 4: booking confirmation
function BookingConfirmPage() {
  const navigate = useNavigate()
  const showToast = useToast()
  const [pending] = useState(readPendingBooking)
  const [master, setMaster] = useState(null)
  const [comment, setComment] = useState('')
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  useEffect(() => {
    if (!pending) return
    api.getMaster(pending.slug).then(setMaster).catch((e) => setError(e.message))
  }, [pending])

  if (!pending || !pending.startTime) {
    return <Navigate to="/" replace />
  }
  if (!master && !error) {
    return <Loading />
  }

  const service = master ? master.services.find((s) => s.id === pending.serviceId) : null

  async function send() {
    setBusy(true)
    setError('')
    try {
      await api.createBooking({ serviceId: pending.serviceId, startTime: pending.startTime, comment })
      clearPendingBooking()
      showToast('Booking request sent. The master will confirm it.')
      navigate('/my-bookings')
    } catch (e) {
      setError(e.message)
      setBusy(false)
    }
  }

  return (
    <>
      <h1>Confirm your booking</h1>
      {error && (
        <div className="form-error">
          {error}{' '}
          <Link className="link" to={'/masters/' + pending.slug}>Choose another time</Link>
        </div>
      )}
      {master && service && (
        <div className="cols cols-wide">
          <div className="card summary">
            <div className="row"><div className="muted small">Master</div><div className="val">{master.fullName}</div></div>
            <div className="row"><div className="muted small">Service</div><div className="val">{service.name}, {service.durationMin} min</div></div>
            <div className="row"><div className="muted small">Date and time</div><div className="val">{formatLongDateTime(pending.startTime)}</div></div>
            <div className="row"><div className="muted small">Price</div><div className="val">{formatPrice(service.priceKzt)}, paid at the studio</div></div>
            {master.address && <div className="row"><div className="muted small">Address</div><div className="val">{master.address}, {master.district} district</div></div>}
            <div className="field">
              <label htmlFor="comment">Comment for the master (optional)</label>
              <input id="comment" className="input" placeholder="For example, I have long hair" maxLength={500}
                     value={comment} onChange={(e) => setComment(e.target.value)} />
            </div>
          </div>
          <div className="card info">
            <h2 className="info-title">Good to know</h2>
            <p>The master confirms your request.</p>
            <p>You can cancel up to 12 hours before the start.</p>
            <p>You can reschedule in My bookings.</p>
            <p>A reminder is sent 24 hours before.</p>
          </div>
        </div>
      )}
      <div className="actions">
        <button type="button" className="btn btn-primary" onClick={send} disabled={busy || !service}>
          {busy ? 'Sending...' : 'Send booking request'}
        </button>
        <Link className="btn btn-secondary" to={'/masters/' + pending.slug}>Back</Link>
      </div>
    </>
  )
}

export default BookingConfirmPage
