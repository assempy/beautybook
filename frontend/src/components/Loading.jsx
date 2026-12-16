function Loading({ text = 'Loading...' }) {
  return (
    <div className="loading">
      <span className="spinner" />
      <span className="muted">{text}</span>
    </div>
  )
}

export default Loading
