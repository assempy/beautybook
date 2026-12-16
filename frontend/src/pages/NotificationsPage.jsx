import { useCallback, useEffect, useState } from 'react'
import { api } from '../api.js'
import EmptyState from '../components/EmptyState.jsx'
import Loading from '../components/Loading.jsx'
import { useToast } from '../components/Toast.jsx'
import { useAuth } from '../context/AuthContext.jsx'
import { formatTimeAgo } from '../utils.js'

function NotificationsPage() {
  const { refreshUnread } = useAuth()
  const showToast = useToast()
  const [items, setItems] = useState([])
  const [loading, setLoading] = useState(true)

  const load = useCallback(() => {
    api
      .notifications()
      .then(setItems)
      .catch((e) => showToast(e.message, 'error'))
      .finally(() => setLoading(false))
  }, [showToast])

  useEffect(() => {
    load()
  }, [load])

  async function readAll() {
    await api.readAllNotifications()
    setItems(items.map((n) => ({ ...n, read: true })))
    refreshUnread()
  }

  async function readOne(item) {
    if (item.read) return
    await api.readNotification(item.id)
    setItems(items.map((n) => (n.id === item.id ? { ...n, read: true } : n)))
    refreshUnread()
  }

  const unread = items.filter((n) => !n.read).length

  return (
    <>
      <div className="page-head">
        <h1>Notifications</h1>
        {unread > 0 && (
          <button type="button" className="btn btn-secondary btn-sm" onClick={readAll}>Mark all as read</button>
        )}
      </div>
      {loading && <Loading />}
      {!loading && items.length === 0 && (
        <EmptyState title="No notifications yet" text="Booking updates and reminders will appear here" />
      )}
      {items.map((n) => (
        <button type="button" key={n.id} className={'card note' + (n.read ? '' : ' note-new')} onClick={() => readOne(n)}>
          <span className="note-dot" />
          <span className="note-text">{n.message}</span>
          <span className="muted small note-time">{formatTimeAgo(n.createdAt)}</span>
        </button>
      ))}
    </>
  )
}

export default NotificationsPage
