import { useEffect, useRef, useState } from 'react'
import { Link, NavLink, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext.jsx'
import { shortName } from '../utils.js'

function BellIcon() {
  return (
    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2"
         strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
      <path d="M18 8a6 6 0 0 0-12 0c0 7-3 9-3 9h18s-3-2-3-9" />
      <path d="M13.73 21a2 2 0 0 1-3.46 0" />
    </svg>
  )
}

// The same top bar on every page. Master mode shows Dashboard, Schedule, Services, Bookings.
function Navbar() {
  const { user, view, setView, logout, unread } = useAuth()
  const [menuOpen, setMenuOpen] = useState(false)
  const menuRef = useRef(null)
  const navigate = useNavigate()

  useEffect(() => {
    function close(event) {
      if (menuRef.current && !menuRef.current.contains(event.target)) {
        setMenuOpen(false)
      }
    }
    document.addEventListener('mousedown', close)
    return () => document.removeEventListener('mousedown', close)
  }, [])

  function go(path) {
    setMenuOpen(false)
    navigate(path)
  }

  function switchView(value) {
    setView(value)
    go(value === 'master' ? '/master/dashboard' : '/')
  }

  function handleLogout() {
    logout()
    go('/')
  }

  let links
  if (!user) {
    links = [
      { to: '/', label: 'Find a master', end: true },
      { to: '/how-it-works', label: 'How it works' },
      { to: '/register?master=1', label: 'For masters' }
    ]
  } else if (view === 'master') {
    links = [
      { to: '/master/dashboard', label: 'Dashboard' },
      { to: '/master/schedule', label: 'Schedule' },
      { to: '/master/services', label: 'Services' },
      { to: '/master/bookings', label: 'Bookings' }
    ]
  } else {
    links = [
      { to: '/', label: 'Find a master', end: true },
      { to: '/my-bookings', label: 'My bookings' }
    ]
  }
  if (user && user.role === 'ADMIN') {
    links = [...links, { to: '/admin', label: 'Admin' }]
  }

  return (
    <header className="topbar">
      <div className="topbar-inner">
        <Link className="logo" to={view === 'master' ? '/master/dashboard' : '/'}>BeautyBook</Link>
        <nav className="nav">
          {links.map((link) => (
            <NavLink key={link.to} to={link.to} end={link.end}>{link.label}</NavLink>
          ))}
        </nav>

        {!user && <Link className="account" to="/login">Log in</Link>}

        {user && (
          <div className="topbar-right">
            <Link to="/notifications" className="bell" title="Notifications">
              <BellIcon />
              {unread > 0 && <span className="bell-count">{unread > 9 ? '9+' : unread}</span>}
            </Link>
            <div className="menu-wrap" ref={menuRef}>
              <button type="button" className="account" onClick={() => setMenuOpen(!menuOpen)}>
                {shortName(user.fullName)}
                {view === 'master' && <span className="mode-tag">master</span>}
              </button>
              {menuOpen && (
                <div className="menu">
                  <div className="menu-head">
                    <div className="menu-name">{user.fullName}</div>
                    <div className="muted small">{user.phone}</div>
                  </div>
                  {view === 'client' && user.masterMode && (
                    <button type="button" onClick={() => switchView('master')}>Switch to master mode</button>
                  )}
                  {view === 'client' && !user.masterMode && (
                    <button type="button" onClick={() => go('/become-master')}>Become a master</button>
                  )}
                  {view === 'master' && (
                    <>
                      <button type="button" onClick={() => go('/master/profile')}>My master profile</button>
                      <button type="button" onClick={() => go('/masters/' + user.masterSlug)}>Open my public page</button>
                      <button type="button" onClick={() => switchView('client')}>Switch to client mode</button>
                    </>
                  )}
                  {view === 'client' && (
                    <button type="button" onClick={() => go('/my-bookings')}>My bookings</button>
                  )}
                  <button type="button" onClick={() => go('/notifications')}>
                    Notifications {unread > 0 && <span className="menu-count">{unread}</span>}
                  </button>
                  {user.role === 'ADMIN' && (
                    <button type="button" onClick={() => go('/admin')}>Admin panel</button>
                  )}
                  <button type="button" className="menu-logout" onClick={handleLogout}>Log out</button>
                </div>
              )}
            </div>
          </div>
        )}
      </div>
    </header>
  )
}

export default Navbar
