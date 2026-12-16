import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { api } from '../../api.js'
import Loading from '../../components/Loading.jsx'
import StatusBadge from '../../components/StatusBadge.jsx'
import { useToast } from '../../components/Toast.jsx'

// Administration: basic statistics and hiding master profiles
function AdminPage() {
  const showToast = useToast()
  const [stats, setStats] = useState(null)
  const [masters, setMasters] = useState([])
  const [busyId, setBusyId] = useState(null)

  function load() {
    api.adminStats().then(setStats).catch((e) => showToast(e.message, 'error'))
    api.adminMasters().then(setMasters).catch(() => {})
  }

  useEffect(load, [])

  async function toggle(master) {
    setBusyId(master.id)
    try {
      await (master.hidden ? api.showMaster(master.id) : api.hideMaster(master.id))
      showToast(master.hidden ? 'Profile is visible again' : 'Profile hidden')
      load()
    } catch (e) {
      showToast(e.message, 'error')
    } finally {
      setBusyId(null)
    }
  }

  if (!stats) {
    return <Loading />
  }

  return (
    <>
      <h1>Administration</h1>
      <div className="stats stats-4">
        <div className="card stat"><div className="num">{stats.usersCount}</div><div className="muted small">Users</div></div>
        <div className="card stat"><div className="num">{stats.mastersCount}</div><div className="muted small">Masters ({stats.hiddenMastersCount} hidden)</div></div>
        <div className="card stat"><div className="num">{stats.bookingsTotal}</div><div className="muted small">Bookings</div></div>
        <div className="card stat">
          <div className="num">{stats.averageRating ? stats.averageRating.toFixed(1) : '-'}</div>
          <div className="muted small">Average rating ({stats.reviewsCount} reviews)</div>
        </div>
      </div>

      <h2>Bookings by status</h2>
      <div className="card status-row">
        {Object.entries(stats.bookingsByStatus).map(([status, count]) => (
          <div className="status-cell" key={status}>
            <StatusBadge status={status} />
            <span className="num-sm">{count}</span>
          </div>
        ))}
      </div>

      <h2>Masters</h2>
      <div className="card table-card">
        <table>
          <thead>
            <tr><th>Master</th><th>Category</th><th>District</th><th>Phone</th><th>Bookings</th><th>Rating</th><th>Status</th><th /></tr>
          </thead>
          <tbody>
            {masters.map((m) => (
              <tr key={m.id}>
                <td className="svc-name">{m.hidden ? m.fullName : <Link className="link" to={'/masters/' + m.slug}>{m.fullName}</Link>}</td>
                <td>{m.category}</td>
                <td>{m.district}</td>
                <td className="muted">{m.phone}</td>
                <td>{m.bookingsCount}</td>
                <td>{m.rating ? '★ ' + m.rating.toFixed(1) : '-'}</td>
                <td><span className={'status ' + (m.hidden ? 'cancelled' : 'confirmed')}>{m.hidden ? 'Hidden' : 'Visible'}</span></td>
                <td>
                  <button type="button" className={'btn btn-sm ' + (m.hidden ? 'btn-secondary' : 'btn-danger')}
                          disabled={busyId === m.id} onClick={() => toggle(m)}>
                    {m.hidden ? 'Show' : 'Hide'}
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </>
  )
}

export default AdminPage
