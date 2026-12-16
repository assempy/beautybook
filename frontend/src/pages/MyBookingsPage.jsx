import { useCallback, useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { api } from '../api.js'
import ConfirmDialog from '../components/ConfirmDialog.jsx'
import EmptyState from '../components/EmptyState.jsx'
import Loading from '../components/Loading.jsx'
import Modal from '../components/Modal.jsx'
import SlotPicker from '../components/SlotPicker.jsx'
import Stars from '../components/Stars.jsx'
import StatusBadge from '../components/StatusBadge.jsx'
import { useToast } from '../components/Toast.jsx'
import { formatDateTime, formatPrice, parseDate } from '../utils.js'

const TABS = [
  { key: 'upcoming', label: 'Upcoming', statuses: ['PENDING', 'CONFIRMED'] },
  { key: 'past', label: 'Past', statuses: ['COMPLETED'] },
  { key: 'cancelled', label: 'Cancelled', statuses: ['CANCELLED', 'DECLINED'] }
]

// Screen 5: client bookings with Reschedule, Cancel and Review
function MyBookingsPage() {
  const showToast = useToast()
  const [bookings, setBookings] = useState([])
  const [loading, setLoading] = useState(true)
  const [tab, setTab] = useState('upcoming')
  const [cancelling, setCancelling] = useState(null)
  const [moving, setMoving] = useState(null)
  const [newTime, setNewTime] = useState(null)
  const [reviewing, setReviewing] = useState(null)
  const [rating, setRating] = useState(5)
  const [reviewText, setReviewText] = useState('')
  const [busy, setBusy] = useState(false)
  const [modalError, setModalError] = useState('')

  const load = useCallback(() => {
    api
      .myBookings()
      .then(setBookings)
      .catch((e) => showToast(e.message, 'error'))
      .finally(() => setLoading(false))
  }, [showToast])

  useEffect(() => {
    load()
  }, [load])

  const current = TABS.find((t) => t.key === tab)
  const shown = bookings
    .filter((b) => current.statuses.includes(b.status))
    .sort((a, b) => {
      const diff = parseDate(a.startTime) - parseDate(b.startTime)
      return tab === 'upcoming' ? diff : -diff
    })

  function count(t) {
    return bookings.filter((b) => t.statuses.includes(b.status)).length
  }

  async function doAction(action, successText, close) {
    setBusy(true)
    setModalError('')
    try {
      await action()
      showToast(successText)
      close()
      load()
    } catch (e) {
      setModalError(e.message)
    } finally {
      setBusy(false)
    }
  }

  function openMove(booking) {
    setMoving(booking)
    setNewTime(null)
    setModalError('')
  }

  function openReview(booking) {
    setReviewing(booking)
    setRating(5)
    setReviewText('')
    setModalError('')
  }

  return (
    <>
      <h1>My bookings</h1>
      <div className="tabs">
        {TABS.map((t) => (
          <button type="button" key={t.key} className={'chip' + (tab === t.key ? ' on' : '')} onClick={() => setTab(t.key)}>
            {t.label} <span className="chip-count">{count(t)}</span>
          </button>
        ))}
      </div>

      {loading && <Loading />}
      {!loading && shown.length === 0 && (
        <EmptyState title="Nothing here yet" text={tab === 'upcoming' ? 'Find a master and book a time' : null}>
          {tab === 'upcoming' && <Link className="btn btn-primary btn-sm" to="/">Find a master</Link>}
        </EmptyState>
      )}

      {shown.map((b) => (
        <div className="card bk" key={b.id}>
          <div>
            <Link className="bk-name" to={'/masters/' + b.masterSlug}>{b.masterName}</Link>
            <div className="muted small">{b.serviceName} · {b.durationMin} min · {formatPrice(b.priceKzt)}</div>
            <div className="bk-time">{formatDateTime(b.startTime)}</div>
            {b.comment && <div className="muted small">Comment: {b.comment}</div>}
          </div>
          <div className="bk-side">
            <StatusBadge status={b.status} />
            <div className="bk-btns">
              {b.canReschedule && (
                <button type="button" className="btn btn-secondary btn-sm" onClick={() => openMove(b)}>Reschedule</button>
              )}
              {b.canCancel && (
                <button type="button" className="btn btn-danger btn-sm" onClick={() => { setCancelling(b); setModalError('') }}>
                  Cancel
                </button>
              )}
              {b.canReview && (
                <button type="button" className="btn btn-primary btn-sm" onClick={() => openReview(b)}>Leave a review</button>
              )}
              {b.rating && <span className="small">Your rating <Stars value={b.rating} size={14} /></span>}
              {(b.status === 'COMPLETED' || b.status === 'CANCELLED' || b.status === 'DECLINED') && (
                <Link className="btn btn-secondary btn-sm" to={'/masters/' + b.masterSlug}>Book again</Link>
              )}
            </div>
            {(b.status === 'PENDING' || b.status === 'CONFIRMED') && !b.canCancel && (
              <span className="muted small">Changes are possible up to 12 hours before the start</span>
            )}
          </div>
        </div>
      ))}

      {cancelling && (
        <ConfirmDialog
          title="Cancel booking?"
          text={`${cancelling.serviceName} with ${cancelling.masterName}, ${formatDateTime(cancelling.startTime)}. The time will be released for other clients.${modalError ? ' Error: ' + modalError : ''}`}
          confirmLabel="Cancel booking"
          danger
          busy={busy}
          onCancel={() => setCancelling(null)}
          onConfirm={() => doAction(() => api.cancelBooking(cancelling.id), 'Booking cancelled', () => setCancelling(null))}
        />
      )}

      {moving && (
        <Modal
          title="Reschedule booking"
          wide
          onClose={() => setMoving(null)}
          footer={
            <>
              <button type="button" className="btn btn-secondary" onClick={() => setMoving(null)}>Back</button>
              <button
                type="button"
                className="btn btn-primary"
                disabled={!newTime || busy}
                onClick={() => doAction(() => api.rescheduleBooking(moving.id, newTime),
                  'Booking moved. The master will confirm the new time.', () => setMoving(null))}
              >
                {busy ? 'Saving...' : 'Move booking'}
              </button>
            </>
          }
        >
          <p className="muted small modal-sub">
            {moving.serviceName} with {moving.masterName} · now {formatDateTime(moving.startTime)}
          </p>
          {modalError && <p className="form-error">{modalError}</p>}
          <SlotPicker slug={moving.masterSlug} serviceId={moving.serviceId} excludeBookingId={moving.id}
                      value={newTime} onChange={setNewTime} />
          {newTime && <p className="sel small">New time: <b>{formatDateTime(newTime)}</b></p>}
        </Modal>
      )}

      {reviewing && (
        <Modal
          title="Leave a review"
          onClose={() => setReviewing(null)}
          footer={
            <>
              <button type="button" className="btn btn-secondary" onClick={() => setReviewing(null)}>Back</button>
              <button
                type="button"
                className="btn btn-primary"
                disabled={busy}
                onClick={() => doAction(() => api.reviewBooking(reviewing.id, { rating, comment: reviewText }),
                  'Thank you for your review!', () => setReviewing(null))}
              >
                {busy ? 'Sending...' : 'Send review'}
              </button>
            </>
          }
        >
          <p className="muted small modal-sub">{reviewing.serviceName} with {reviewing.masterName}</p>
          {modalError && <p className="form-error">{modalError}</p>}
          <div className="field">
            <label>Rating</label>
            <Stars value={rating} onChange={setRating} size={30} />
          </div>
          <div className="field">
            <label htmlFor="review">Review (optional)</label>
            <textarea id="review" className="input" rows={4} maxLength={1000} placeholder="What did you like?"
                      value={reviewText} onChange={(e) => setReviewText(e.target.value)} />
          </div>
        </Modal>
      )}
    </>
  )
}

export default MyBookingsPage
