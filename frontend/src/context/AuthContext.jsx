import { createContext, useCallback, useContext, useEffect, useState } from 'react'
import { api, getToken, setToken } from '../api.js'

const AuthContext = createContext(null)
const VIEW_KEY = 'bb_view'

function readView() {
  try {
    return localStorage.getItem(VIEW_KEY) || 'client'
  } catch {
    return 'client'
  }
}

// Keeps the logged-in user, the JWT and the current mode (client or master) for the whole app
export function AuthProvider({ children }) {
  const [user, setUser] = useState(null)
  const [loading, setLoading] = useState(true)
  const [view, setViewState] = useState(readView)
  const [unread, setUnread] = useState(0)

  useEffect(() => {
    if (!getToken()) {
      setLoading(false)
      return
    }
    api
      .me()
      .then(setUser)
      .catch(() => setToken(null))
      .finally(() => setLoading(false))
  }, [])

  const refreshUnread = useCallback(() => {
    if (!getToken()) return
    api
      .unreadCount()
      .then((data) => setUnread(data.count))
      .catch(() => {})
  }, [])

  useEffect(() => {
    if (!user) {
      setUnread(0)
      return undefined
    }
    refreshUnread()
    const timer = setInterval(refreshUnread, 30000)
    return () => clearInterval(timer)
  }, [user, refreshUnread])

  const setView = useCallback((value) => {
    setViewState(value)
    try {
      localStorage.setItem(VIEW_KEY, value)
    } catch {
      // ignore
    }
  }, [])

  async function login(phone, password) {
    const data = await api.login({ phone, password })
    setToken(data.token)
    setUser(data.user)
    setView(data.user.masterMode ? 'master' : 'client')
    return data.user
  }

  async function register(form) {
    const data = await api.register(form)
    setToken(data.token)
    setUser(data.user)
    setView('client')
    return data.user
  }

  function logout() {
    setToken(null)
    setUser(null)
    setView('client')
  }

  const refreshUser = useCallback(async () => {
    const fresh = await api.me()
    setUser(fresh)
    return fresh
  }, [])

  const value = {
    user,
    loading,
    login,
    register,
    logout,
    refreshUser,
    view: user && user.masterMode ? view : 'client',
    setView,
    unread,
    refreshUnread
  }

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export function useAuth() {
  return useContext(AuthContext)
}
