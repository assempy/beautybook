function EmptyState({ title, text, children }) {
  return (
    <div className="card empty">
      <div className="empty-icon">✿</div>
      <div className="empty-title">{title}</div>
      {text && <p className="muted small">{text}</p>}
      {children}
    </div>
  )
}

export default EmptyState
