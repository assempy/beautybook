import { useCallback, useEffect, useState } from 'react'
import { api } from '../../api.js'
import EmptyState from '../../components/EmptyState.jsx'
import Loading from '../../components/Loading.jsx'
import Stars from '../../components/Stars.jsx'
import StatusBadge from '../../components/StatusBadge.jsx'
import { useToast } from '../../components/Toast.jsx'
import { formatDateTime, formatPrice, STATUS_LABELS } from '../../utils.js'

const FILTERS = ['ALL', 'PENDING', 'CONFIRMED', 'COMPLETED', 'DECLINED', 'CANCELLED']

// Full booking history of the master
function MasterBookingsPage() {
  const showToast = useToast()
  const [filter, setFilter] = useState('ALL')
  const [bookings, setBookings] = useState(null)
  const [busyId, setBusyId] = useState(null)

  const load = useCallback(() => {
    api.masterBookings(filter).then(setBookings).catch((e) => showToast(e.message, 'error'))
  }, [filter, showToast])

  useEffect(() => {
    setBookings(null)
    load()
  }, [load])

  async function act(id, action, text) {
    setBusyId(id)
    try {
      await action(id)
      showToast(text)
      load()
    } catch (e) {
      showToast(e.message, 'error')
    } finally {
      setBusyId(null)
    }
  }

  return (
    <>
      <h1>Bookings</h1>
      <div className="tabs">
        {FILTERS.map((f) => (
          <button type="button" key={f} className={'chip' + (filter === f ? ' on' : '')} onClick={() => setFilter(f)}>
            {f === 'ALL' ? 'All' : STATUS_LABELS[f]}
          </button>
        ))}
      </div>
      {!bookings && <Loading />}
      {bookings && bookings.length === 0 && <EmptyState title="No bookings" text="Bookings with this status will appear here" />}
      {bookings && bookings.map((b) => (
        <div className="card bk" key={b.id}>
          <div>
            <div className="bk-name">{b.clientName} <span className="muted small">{b.clientPhone}</span></div>
            <div className="muted small">{b.serviceName} · {b.durationMin} min · {formatPrice(b.priceKzt)}</div>
            <div className="bk-time">{formatDateTime(b.startTime)}</div>
            {b.comment && <div className="small rq-comment">“{b.comment}”</div>}
          </div>
          <div className="bk-side">
            <StatusBadge status={b.status} />
            <div className="bk-btns">
              {b.status === 'PENDING' && (
                <>
                  <button type="button" className="btn btn-success btn-sm" disabled={busyId === b.id}
                          onClick={() => act(b.id, api.confirmBooking, 'Booking confirmed')}>Confirm</button>
                  <button type="button" className="btn btn-danger btn-sm" disabled={busyId === b.id}
                          onClick={() => act(b.id, api.declineBooking, 'Request declined')}>Decline</button>
                </>
              )}
              {b.canComplete && (
                <button type="button" className="btn btn-secondary btn-sm" disabled={busyId === b.id}
                        onClick={() => act(b.id, api.completeBooking, 'Marked as completed')}>Mark completed</button>
              )}
              {b.rating && <span className="small">Client rating <Stars value={b.rating} size={14} /></span>}
            </div>
          </div>
        </div>
      ))}
    </>
  )
}

export default MasterBookingsPage
