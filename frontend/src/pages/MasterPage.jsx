import { useEffect, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { api } from '../api.js'
import Avatar from '../components/Avatar.jsx'
import Loading from '../components/Loading.jsx'
import SlotPicker from '../components/SlotPicker.jsx'
import Stars from '../components/Stars.jsx'
import { useAuth } from '../context/AuthContext.jsx'
import { formatDate, formatDateTime, formatPrice, savePendingBooking } from '../utils.js'

// Screen 3: master public page with services and free time slots
function MasterPage() {
  const { slug } = useParams()
  const { user } = useAuth()
  const navigate = useNavigate()
  const [master, setMaster] = useState(null)
  const [error, setError] = useState('')
  const [serviceId, setServiceId] = useState(null)
  const [startTime, setStartTime] = useState(null)

  useEffect(() => {
    setMaster(null)
    setError('')
    api
      .getMaster(slug)
      .then((data) => {
        setMaster(data)
        setServiceId(data.services.length > 0 ? data.services[0].id : null)
      })
      .catch((e) => setError(e.message))
  }, [slug])

  if (error) {
    return (
      <div className="card empty">
        <div className="empty-title">{error}</div>
        <Link className="btn btn-primary btn-sm" to="/">Back to catalog</Link>
      </div>
    )
  }
  if (!master) {
    return <Loading />
  }

  const service = master.services.find((s) => s.id === serviceId)
  const isOwnPage = user && user.masterSlug === slug

  function continueBooking() {
    savePendingBooking({ slug, serviceId, startTime })
    navigate(user ? '/book' : '/login?redirect=/book')
  }

  return (
    <>
      <div className="card profile">
        <Avatar photoUrl={master.photoUrl} initials={master.initials} className="avatar" />
        <div>
          <h1 className="p-name">{master.fullName}</h1>
          <p className="muted">
            {master.title}, {master.city}, {master.district} district
            {master.rating && <> &nbsp; &#9733; {master.rating.toFixed(1)} ({master.reviewsCount} reviews)</>}
          </p>
          {master.address && <p className="muted small">{master.address}</p>}
          {master.bio && <p className="p-bio">{master.bio}</p>}
        </div>
      </div>

      {isOwnPage && <p className="info-line">This is how clients see your page.</p>}

      <div className="cols">
        <section>
          <h2>Services</h2>
          {master.services.length === 0 && <p className="muted">The master has not added services yet.</p>}
          {master.services.map((s) => (
            <button
              type="button"
              key={s.id}
              className={'card svc svc-btn' + (s.id === serviceId ? ' svc-on' : '')}
              onClick={() => setServiceId(s.id)}
            >
              <div>
                <div className="svc-name">{s.name}</div>
                <div className="muted small">{s.durationMin} min</div>
              </div>
              <div className="price">{formatPrice(s.priceKzt)}</div>
            </button>
          ))}
        </section>
        <section>
          <h2>Choose a time</h2>
          <div className="card slots">
            <SlotPicker slug={slug} serviceId={serviceId} value={startTime} onChange={setStartTime} />
            <p className="muted small sel">
              {startTime && service ? `Selected: ${formatDateTime(startTime)}, ${service.name}` : 'Choose a day and a time'}
            </p>
            <button
              type="button"
              className="btn btn-primary btn-block"
              disabled={!startTime || isOwnPage}
              onClick={continueBooking}
            >
              Continue to booking
            </button>
          </div>
        </section>
      </div>

      <section className="reviews">
        <h2>Reviews {master.reviewsCount > 0 && <span className="muted">({master.reviewsCount})</span>}</h2>
        {master.reviews.length === 0 && <p className="muted">No reviews yet.</p>}
        <div className="review-grid">
          {master.reviews.map((r) => (
            <div className="card review" key={r.id}>
              <div className="review-head">
                <span className="svc-name">{r.clientName}</span>
                <Stars value={r.rating} />
              </div>
              <div className="muted small">{r.serviceName} · {formatDate(r.createdAt)}</div>
              {r.comment && <p className="review-text">{r.comment}</p>}
            </div>
          ))}
        </div>
      </section>
    </>
  )
}

export default MasterPage
