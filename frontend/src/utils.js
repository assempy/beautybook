export const CATEGORIES = [
  { value: 'HAIR', label: 'Hair', title: 'Hair stylist' },
  { value: 'BROWS', label: 'Brows', title: 'Brow artist' },
  { value: 'NAILS', label: 'Nails', title: 'Nail artist' },
  { value: 'PEDICURE', label: 'Pedicure', title: 'Pedicure specialist' },
  { value: 'MAKEUP', label: 'Makeup', title: 'Makeup artist' }
]

export const DISTRICTS = ['Alatau', 'Almaly', 'Auezov', 'Bostandyk', 'Medeu', 'Nauryzbay', 'Turksib', 'Zhetysu']

export const STATUS_LABELS = {
  PENDING: 'Pending',
  CONFIRMED: 'Confirmed',
  DECLINED: 'Declined',
  CANCELLED: 'Cancelled',
  COMPLETED: 'Completed'
}

export const WEEK_DAYS = {
  MONDAY: 'Mon',
  TUESDAY: 'Tue',
  WEDNESDAY: 'Wed',
  THURSDAY: 'Thu',
  FRIDAY: 'Fri',
  SATURDAY: 'Sat',
  SUNDAY: 'Sun'
}

const SHORT_DAYS = ['Sun', 'Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat']
const LONG_DAYS = ['Sunday', 'Monday', 'Tuesday', 'Wednesday', 'Thursday', 'Friday', 'Saturday']
const SHORT_MONTHS = ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun', 'Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec']
const LONG_MONTHS = ['January', 'February', 'March', 'April', 'May', 'June', 'July', 'August', 'September',
  'October', 'November', 'December']

// "2026-12-05T13:00" or "2026-12-05" -> Date in local time (no time zone shift)
export function parseDate(text) {
  const [datePart, timePart = '00:00'] = text.split('T')
  const [year, month, day] = datePart.split('-').map(Number)
  const [hour, minute] = timePart.split(':').map(Number)
  return new Date(year, month - 1, day, hour, minute)
}

export function formatPrice(value) {
  if (value === null || value === undefined) {
    return ''
  }
  return value.toLocaleString('ru-RU') + ' KZT'
}

// "Tue 3 Nov, 13:00"
export function formatDateTime(text) {
  const d = parseDate(text)
  return `${SHORT_DAYS[d.getDay()]} ${d.getDate()} ${SHORT_MONTHS[d.getMonth()]}, ${pad(d.getHours())}:${pad(d.getMinutes())}`
}

// "Tuesday, 3 November, 13:00"
export function formatLongDateTime(text) {
  const d = parseDate(text)
  return `${LONG_DAYS[d.getDay()]}, ${d.getDate()} ${LONG_MONTHS[d.getMonth()]}, ${pad(d.getHours())}:${pad(d.getMinutes())}`
}

// "3 Nov 2026"
export function formatDate(text) {
  const d = parseDate(text)
  return `${d.getDate()} ${SHORT_MONTHS[d.getMonth()]} ${d.getFullYear()}`
}

// Day chip: "Tue 3"
export function formatDayChip(text) {
  const d = parseDate(text)
  return `${SHORT_DAYS[d.getDay()]} ${d.getDate()}`
}

export function formatTimeAgo(text) {
  const minutes = Math.round((Date.now() - parseDate(text).getTime()) / 60000)
  if (minutes < 1) return 'just now'
  if (minutes < 60) return minutes + ' min ago'
  if (minutes < 60 * 24) return Math.round(minutes / 60) + ' h ago'
  return formatDate(text.split('T')[0])
}

export function todayIso() {
  const d = new Date()
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}`
}

export function isFuture(text) {
  return parseDate(text).getTime() > Date.now()
}

export function shortName(fullName) {
  if (!fullName) return ''
  const parts = fullName.trim().split(/\s+/)
  if (parts.length < 2) return parts[0]
  return parts[1].endsWith('.') ? `${parts[0]} ${parts[1]}` : `${parts[0]} ${parts[1][0]}.`
}

export function initials(fullName) {
  return (fullName || '')
    .trim()
    .split(/\s+/)
    .slice(0, 2)
    .map((part) => part[0].toUpperCase())
    .join('')
}

export function categoryTitle(value) {
  const category = CATEGORIES.find((c) => c.value === value)
  return category ? category.title : value
}

// Time options for the schedule: 06:00, 06:30 ... 23:30
export const TIME_OPTIONS = Array.from({ length: 36 }, (_, i) => {
  const minutes = 6 * 60 + i * 30
  return `${pad(Math.floor(minutes / 60))}:${pad(minutes % 60)}`
})

function pad(number) {
  return String(number).padStart(2, '0')
}

// Booking that the guest started before logging in (kept until the booking is sent)
const PENDING_KEY = 'bb_pending_booking'

export function savePendingBooking(data) {
  try {
    sessionStorage.setItem(PENDING_KEY, JSON.stringify(data))
  } catch {
    // ignore
  }
}

export function readPendingBooking() {
  try {
    const text = sessionStorage.getItem(PENDING_KEY)
    return text ? JSON.parse(text) : null
  } catch {
    return null
  }
}

export function clearPendingBooking() {
  try {
    sessionStorage.removeItem(PENDING_KEY)
  } catch {
    // ignore
  }
}
