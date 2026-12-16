import { useCallback, useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { api } from '../../api.js'
import EmptyState from '../../components/EmptyState.jsx'
import Loading from '../../components/Loading.jsx'
import { useToast } from '../../components/Toast.jsx'
import { useAuth } from '../../context/AuthContext.jsx'
import { formatDateTime, formatPrice, parseDate } from '../../utils.js'

// Screen 6: master dashboard with statistics and pending requests
function DashboardPage() {
  const { refreshUnread } = useAuth()
  const showToast = useToast()
  const [data, setData] = useState(null)
  const [busyId, setBusyId] = useState(null)

  const load = useCallback(() => {
    api.dashboard().then(setData).catch((e) => showToast(e.message, 'error'))
  }, [showToast])

  useEffect(() => {
    load()
  }, [load])

  async function act(id, action, text) {
    setBusyId(id)
    try {
      await action(id)
      showToast(text)
      load()
      refreshUnread()
    } catch (e) {
      showToast(e.message, 'error')
    } finally {
      setBusyId(null)
    }
  }

  if (!data) {
    return <Loading />
  }

  return (
    <>
      <div className="page-head">
        <h1>Master dashboard</h1>
        {data.rating && <span className="rating">&#9733; {data.rating.toFixed(1)} <span className="muted small">({data.reviewsCount} reviews)</span></span>}
      </div>
      <div className="stats">
        <div className="card stat"><div className="num">{data.bookingsThisWeek}</div><div className="muted small">Bookings this week</div></div>
        <div className="card stat"><div className="num">{data.pendingCount}</div><div className="muted small">Pending requests</div></div>
        <div className="card stat"><div className="num">{data.freeSlotsToday}</div><div className="muted small">Free slots today</div></div>
      </div>

      <h2>Pending requests</h2>
      {data.pending.length === 0 && <EmptyState title="No pending requests" text="New booking requests will appear here" />}
      {data.pending.map((b) => (
        <div className="card rq" key={b.id}>
          <div>
            <div className="rq-name">{b.clientName} <span className="muted small">{b.clientPhone}</span></div>
            <div className="muted small">{b.serviceName}, {formatDateTime(b.startTime)} · {formatPrice(b.priceKzt)}</div>
            {b.comment && <div className="small rq-comment">“{b.comment}”</div>}
          </div>
          <div className="rq-btns">
            <button type="button" className="btn btn-success btn-sm" disabled={busyId === b.id}
                    onClick={() => act(b.id, api.confirmBooking, 'Booking confirmed')}>Confirm</button>
            <button type="button" className="btn btn-danger btn-sm" disabled={busyId === b.id}
                    onClick={() => act(b.id, api.declineBooking, 'Request declined')}>Decline</button>
          </div>
        </div>
      ))}

      <p className="today">
        Today: {data.todayConfirmedCount} confirmed {data.todayConfirmedCount === 1 ? 'appointment' : 'appointments'}
        {data.nextAppointmentTime ? `, the next one at ${data.nextAppointmentTime}` : ''}
      </p>

      {data.today.length > 0 && (
        <div className="today-list">
          {data.today.map((b) => (
            <div className="card today-item" key={b.id}>
              <span className="today-time">{b.startTime.split('T')[1]}</span>
              <div>
                <div className="svc-name">{b.clientName}</div>
                <div className="muted small">{b.serviceName}, {b.durationMin} min</div>
              </div>
              {b.canComplete && (
                <button type="button" className="btn btn-secondary btn-sm" disabled={busyId === b.id}
                        onClick={() => act(b.id, api.completeBooking, 'Marked as completed')}>Completed</button>
              )}
              {!b.canComplete && parseDate(b.startTime) > new Date() && <span className="muted small">upcoming</span>}
            </div>
          ))}
        </div>
      )}
      <p className="small"><Link className="link" to="/master/bookings">Open full booking history</Link></p>
    </>
  )
}

export default DashboardPage
