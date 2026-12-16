import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { api } from '../api.js'
import Avatar from '../components/Avatar.jsx'
import EmptyState from '../components/EmptyState.jsx'
import Loading from '../components/Loading.jsx'
import { CATEGORIES, DISTRICTS, formatPrice } from '../utils.js'

// Screen 1: catalog and search
function CatalogPage() {
  const [text, setText] = useState('')
  const [district, setDistrict] = useState('')
  const [category, setCategory] = useState('')
  const [search, setSearch] = useState('')
  const [masters, setMasters] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    setLoading(true)
    setError('')
    api
      .searchMasters({ q: search, category, district })
      .then(setMasters)
      .catch((e) => setError(e.message))
      .finally(() => setLoading(false))
  }, [search, category, district])

  function submit(event) {
    event.preventDefault()
    setSearch(text.trim())
  }

  function reset() {
    setText('')
    setSearch('')
    setDistrict('')
    setCategory('')
  }

  return (
    <>
      <h1 className="hero">Book a beauty professional in Almaty</h1>
      <form className="card search" onSubmit={submit}>
        <input
          className="input search-input"
          placeholder="Search by name, service or district"
          value={text}
          onChange={(e) => setText(e.target.value)}
        />
        <select className="input search-select" value={district} onChange={(e) => setDistrict(e.target.value)}>
          <option value="">All districts</option>
          {DISTRICTS.map((d) => (
            <option key={d} value={d}>{d} district</option>
          ))}
        </select>
        <button type="submit" className="btn btn-primary">Search</button>
      </form>

      <div className="chips">
        <button type="button" className={'chip' + (category === '' ? ' on' : '')} onClick={() => setCategory('')}>All</button>
        {CATEGORIES.map((c) => (
          <button
            type="button"
            key={c.value}
            className={'chip' + (category === c.value ? ' on' : '')}
            onClick={() => setCategory(c.value)}
          >
            {c.label}
          </button>
        ))}
      </div>

      {loading && <Loading />}
      {error && <p className="form-error">{error}</p>}
      {!loading && !error && masters.length === 0 && (
        <EmptyState title="No masters found" text="Try another search or category">
          <button type="button" className="btn btn-secondary btn-sm" onClick={reset}>Reset filters</button>
        </EmptyState>
      )}

      {!loading && masters.length > 0 && (
        <>
          <p className="muted small found">Found: {masters.length}</p>
          <div className="grid">
            {masters.map((m) => (
              <div className="card m-card" key={m.id}>
                <Avatar photoUrl={m.photoUrl} initials={m.initials} className="m-photo" />
                <div className="m-body">
                  <div className="m-name">{m.fullName}</div>
                  <div className="muted small">{m.title}</div>
                  <div className="muted small">{m.district} district</div>
                  <div className="m-row">
                    <span className="price">{m.minPrice ? 'from ' + formatPrice(m.minPrice) : 'No services yet'}</span>
                    <span className="rating">
                      {m.rating ? <>&#9733; {m.rating.toFixed(1)} <span className="muted small">({m.reviewsCount})</span></>
                        : <span className="muted small">New</span>}
                    </span>
                  </div>
                  <Link className="btn btn-primary btn-block" to={'/masters/' + m.slug}>View and book</Link>
                </div>
              </div>
            ))}
          </div>
        </>
      )}
    </>
  )
}

export default CatalogPage
