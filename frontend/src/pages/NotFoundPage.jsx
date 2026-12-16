import { Link } from 'react-router-dom'

function NotFoundPage() {
  return (
    <div className="card empty">
      <div className="empty-icon">404</div>
      <div className="empty-title">Page not found</div>
      <Link className="btn btn-primary btn-sm" to="/">Back to catalog</Link>
    </div>
  )
}

export default NotFoundPage
