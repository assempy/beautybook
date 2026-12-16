import { createContext, useCallback, useContext, useState } from 'react'

const ToastContext = createContext(() => {})

// Small pop-up messages in the corner: success or error
export function ToastProvider({ children }) {
  const [toasts, setToasts] = useState([])

  const showToast = useCallback((message, type = 'success') => {
    const id = Date.now() + Math.random()
    setToasts((list) => [...list, { id, message, type }])
    setTimeout(() => setToasts((list) => list.filter((t) => t.id !== id)), 4000)
  }, [])

  return (
    <ToastContext.Provider value={showToast}>
      {children}
      <div className="toasts">
        {toasts.map((toast) => (
          <div key={toast.id} className={'toast toast-' + toast.type}>
            <span className="toast-icon">{toast.type === 'error' ? '!' : '✓'}</span>
            {toast.message}
          </div>
        ))}
      </div>
    </ToastContext.Provider>
  )
}

export function useToast() {
  return useContext(ToastContext)
}
