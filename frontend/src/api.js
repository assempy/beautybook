// All requests to the Spring Boot backend are here
export const SERVER_URL = 'http://localhost:8080'
const TOKEN_KEY = 'bb_token'

export class ApiError extends Error {
  constructor(message, status, fieldErrors) {
    super(message)
    this.status = status
    this.fieldErrors = fieldErrors || {}
  }
}

export function getToken() {
  try {
    return localStorage.getItem(TOKEN_KEY)
  } catch {
    return null
  }
}

export function setToken(token) {
  try {
    if (token) {
      localStorage.setItem(TOKEN_KEY, token)
    } else {
      localStorage.removeItem(TOKEN_KEY)
    }
  } catch {
    // storage is not available: the user stays logged in until the page is reloaded
  }
}

export function imageUrl(path) {
  return path ? SERVER_URL + path : null
}

function query(params) {
  const search = new URLSearchParams()
  Object.entries(params).forEach(([key, value]) => {
    if (value !== undefined && value !== null && value !== '') {
      search.append(key, value)
    }
  })
  const text = search.toString()
  return text ? '?' + text : ''
}

async function request(path, { method = 'GET', body, form } = {}) {
  const headers = {}
  const token = getToken()
  if (token) {
    // JWT is sent with every request
    headers.Authorization = 'Bearer ' + token
  }
  let payload
  if (form) {
    payload = form
  } else if (body !== undefined) {
    headers['Content-Type'] = 'application/json'
    payload = JSON.stringify(body)
  }

  let response
  try {
    response = await fetch(SERVER_URL + '/api' + path, { method, headers, body: payload })
  } catch {
    throw new ApiError('Server is not available. Check that the backend is running.', 0)
  }

  if (response.status === 204) {
    return null
  }
  let data = null
  try {
    data = await response.json()
  } catch {
    data = null
  }
  if (!response.ok) {
    throw new ApiError((data && data.message) || 'Something went wrong', response.status, data && data.fieldErrors)
  }
  return data
}

function post(path, body) {
  return request(path, { method: 'POST', body })
}

export const api = {
  // auth
  register: (data) => post('/auth/register', data),
  login: (data) => post('/auth/login', data),
  me: () => request('/auth/me'),

  // catalog (public)
  searchMasters: (params) => request('/masters' + query(params)),
  getMaster: (slug) => request('/masters/' + slug),
  getDays: (slug, serviceId, excludeBookingId) =>
    request('/masters/' + slug + '/days' + query({ serviceId, excludeBookingId })),
  getSlots: (slug, serviceId, date, excludeBookingId) =>
    request('/masters/' + slug + '/slots' + query({ serviceId, date, excludeBookingId })),

  // client bookings
  createBooking: (data) => post('/bookings', data),
  myBookings: () => request('/bookings/my'),
  cancelBooking: (id) => post('/bookings/' + id + '/cancel'),
  rescheduleBooking: (id, startTime) => post('/bookings/' + id + '/reschedule', { startTime }),
  reviewBooking: (id, data) => post('/bookings/' + id + '/review', data),

  // notifications
  notifications: () => request('/notifications'),
  unreadCount: () => request('/notifications/unread-count'),
  readAllNotifications: () => post('/notifications/read-all'),
  readNotification: (id) => post('/notifications/' + id + '/read'),

  // master mode
  createMasterProfile: (data) => post('/master/profile', data),
  getMasterProfile: () => request('/master/profile'),
  updateMasterProfile: (data) => request('/master/profile', { method: 'PUT', body: data }),
  uploadMasterPhoto: (file) => {
    const form = new FormData()
    form.append('photo', file)
    return request('/master/profile/photo', { method: 'POST', form })
  },
  masterServices: () => request('/master/services'),
  createService: (data) => post('/master/services', data),
  updateService: (id, data) => request('/master/services/' + id, { method: 'PUT', body: data }),
  deleteService: (id) => request('/master/services/' + id, { method: 'DELETE' }),
  getSchedule: () => request('/master/schedule'),
  saveSchedule: (days) => request('/master/schedule', { method: 'PUT', body: { days } }),
  getDaysOff: () => request('/master/days-off'),
  addDayOff: (data) => post('/master/days-off', data),
  deleteDayOff: (id) => request('/master/days-off/' + id, { method: 'DELETE' }),
  dashboard: () => request('/master/dashboard'),
  masterBookings: (status) => request('/master/bookings' + query({ status })),
  confirmBooking: (id) => post('/master/bookings/' + id + '/confirm'),
  declineBooking: (id) => post('/master/bookings/' + id + '/decline'),
  completeBooking: (id) => post('/master/bookings/' + id + '/complete'),

  // admin
  adminStats: () => request('/admin/stats'),
  adminMasters: () => request('/admin/masters'),
  hideMaster: (id) => post('/admin/masters/' + id + '/hide'),
  showMaster: (id) => post('/admin/masters/' + id + '/show')
}
