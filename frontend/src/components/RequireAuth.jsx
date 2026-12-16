import { Navigate, useLocation } from 'react-router-dom'
import { useAuth } from '../context/AuthContext.jsx'
import Loading from './Loading.jsx'

// Protects pages on the frontend. The backend checks the same roles again with Spring Security.
function RequireAuth({ role, children }) {
  const { user, loading } = useAuth()
  const location = useLocation()

  if (loading) {
    return <Loading />
  }
  if (!user) {
    return <Navigate to={'/login?redirect=' + encodeURIComponent(location.pathname + location.search)} replace />
  }
  if (role === 'master' && !user.masterMode) {
    return <Navigate to="/become-master" replace />
  }
  if (role === 'admin' && user.role !== 'ADMIN') {
    return <Navigate to="/" replace />
  }
  return children
}

export default RequireAuth
