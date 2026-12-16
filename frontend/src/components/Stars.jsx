import { useState } from 'react'

// Read-only stars, or clickable stars when onChange is passed
function Stars({ value = 0, onChange, size = 16 }) {
  const [hover, setHover] = useState(0)
  const shown = hover || value
  return (
    <span className={'stars' + (onChange ? ' stars-input' : '')} style={{ fontSize: size }}>
      {[1, 2, 3, 4, 5].map((n) => (
        <span
          key={n}
          className={n <= shown ? 'star on' : 'star'}
          onMouseEnter={onChange ? () => setHover(n) : undefined}
          onMouseLeave={onChange ? () => setHover(0) : undefined}
          onClick={onChange ? () => onChange(n) : undefined}
        >
          ★
        </span>
      ))}
    </span>
  )
}

export default Stars
