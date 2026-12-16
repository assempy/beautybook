import { useEffect, useState } from 'react'
import { api } from '../api.js'
import { formatDayChip } from '../utils.js'

// Days for the next 2 weeks and free times for the chosen day.
// value / onChange use "2026-12-05T13:00"
function SlotPicker({ slug, serviceId, excludeBookingId, value, onChange }) {
  const [days, setDays] = useState([])
  const [date, setDate] = useState(null)
  const [slots, setSlots] = useState([])
  const [loadingDays, setLoadingDays] = useState(false)
  const [loadingSlots, setLoadingSlots] = useState(false)
  const [error, setError] = useState('')

  useEffect(() => {
    if (!serviceId) return
    setLoadingDays(true)
    setError('')
    onChange(null)
    api
      .getDays(slug, serviceId, excludeBookingId)
      .then((list) => {
        setDays(list)
        const first = list.find((d) => d.freeCount > 0)
        setDate(first ? first.date : null)
      })
      .catch((e) => setError(e.message))
      .finally(() => setLoadingDays(false))
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [slug, serviceId, excludeBookingId])

  useEffect(() => {
    if (!date || !serviceId) {
      setSlots([])
      return
    }
    setLoadingSlots(true)
    api
      .getSlots(slug, serviceId, date, excludeBookingId)
      .then(setSlots)
      .catch((e) => setError(e.message))
      .finally(() => setLoadingSlots(false))
  }, [slug, serviceId, date, excludeBookingId])

  function chooseDay(day) {
    if (day.freeCount === 0) return
    setDate(day.date)
    onChange(null)
  }

  if (!serviceId) {
    return <p className="muted small">Choose a service first</p>
  }
  if (error) {
    return <p className="form-error">{error}</p>
  }

  const hasFreeDays = days.some((d) => d.freeCount > 0)

  return (
    <div className="slot-picker">
      <div className="days">
        {loadingDays && <span className="muted small">Loading days...</span>}
        {!loadingDays &&
          days.map((day) => (
            <button
              type="button"
              key={day.date}
              className={'chip day-chip' + (day.date === date ? ' on' : '') + (day.freeCount === 0 ? ' off' : '')}
              onClick={() => chooseDay(day)}
              disabled={day.freeCount === 0}
              title={day.freeCount === 0 ? 'No free time' : day.freeCount + ' free slots'}
            >
              {formatDayChip(day.date)}
            </button>
          ))}
      </div>

      {!loadingDays && !hasFreeDays && <p className="muted small">No free time in the next two weeks</p>}

      {date && (
        <div className="times">
          {loadingSlots && <span className="muted small">Loading times...</span>}
          {!loadingSlots && slots.length === 0 && <span className="muted small">No free time on this day</span>}
          {!loadingSlots &&
            slots.map((time) => {
              const full = date + 'T' + time
              return (
                <button
                  type="button"
                  key={time}
                  className={'chip t' + (value === full ? ' on' : '')}
                  onClick={() => onChange(full)}
                >
                  {time}
                </button>
              )
            })}
        </div>
      )}
    </div>
  )
}

export default SlotPicker
