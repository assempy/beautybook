import { useEffect, useRef, useState } from 'react'
import { Link } from 'react-router-dom'
import { api } from '../../api.js'
import Avatar from '../../components/Avatar.jsx'
import Loading from '../../components/Loading.jsx'
import { useToast } from '../../components/Toast.jsx'
import { CATEGORIES, DISTRICTS, initials } from '../../utils.js'

// Master profile: photo, category, district, address and bio
function ProfilePage() {
  const showToast = useToast()
  const fileRef = useRef(null)
  const [profile, setProfile] = useState(null)
  const [form, setForm] = useState(null)
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  useEffect(() => {
    api.getMasterProfile().then((data) => {
      setProfile(data)
      setForm({ category: data.category, city: data.city, district: data.district, address: data.address || '', bio: data.bio || '' })
    }).catch((e) => setError(e.message))
  }, [])

  function change(name, value) {
    setForm({ ...form, [name]: value })
  }

  async function save(event) {
    event.preventDefault()
    setBusy(true)
    setError('')
    try {
      setProfile(await api.updateMasterProfile(form))
      showToast('Profile saved')
    } catch (e) {
      setError(e.message)
    } finally {
      setBusy(false)
    }
  }

  async function upload(event) {
    const file = event.target.files[0]
    event.target.value = ''
    if (!file) return
    if (!['image/jpeg', 'image/png', 'image/webp'].includes(file.type)) {
      showToast('Only JPG, PNG or WEBP images', 'error')
      return
    }
    if (file.size > 5 * 1024 * 1024) {
      showToast('File is too large, maximum 5 MB', 'error')
      return
    }
    try {
      setProfile(await api.uploadMasterPhoto(file))
      showToast('Photo updated')
    } catch (e) {
      showToast(e.message, 'error')
    }
  }

  if (!profile || !form) {
    return error ? <p className="form-error">{error}</p> : <Loading />
  }

  return (
    <>
      <div className="page-head">
        <h1>My master profile</h1>
        <Link className="btn btn-secondary btn-sm" to={'/masters/' + profile.slug}>Open public page</Link>
      </div>
      {profile.hidden && <p className="form-error">Your profile is hidden by the administrator and is not shown in the catalog.</p>}
      <div className="cols cols-wide">
        <form className="card summary" onSubmit={save}>
          {error && <p className="form-error">{error}</p>}
          <div className="field">
            <label>Category</label>
            <div className="chips chips-tight">
              {CATEGORIES.map((c) => (
                <button type="button" key={c.value} className={'chip' + (form.category === c.value ? ' on' : '')}
                        onClick={() => change('category', c.value)}>{c.title}</button>
              ))}
            </div>
          </div>
          <div className="form-grid">
            <div className="field">
              <label htmlFor="city">City</label>
              <input id="city" className="input" value={form.city} onChange={(e) => change('city', e.target.value)} required />
            </div>
            <div className="field">
              <label htmlFor="district">District</label>
              <select id="district" className="input" value={form.district} onChange={(e) => change('district', e.target.value)} required>
                {DISTRICTS.map((d) => <option key={d} value={d}>{d}</option>)}
              </select>
            </div>
          </div>
          <div className="field">
            <label htmlFor="address">Studio address</label>
            <input id="address" className="input" value={form.address} onChange={(e) => change('address', e.target.value)} />
          </div>
          <div className="field">
            <label htmlFor="bio">About you</label>
            <textarea id="bio" className="input" rows={4} maxLength={1000} value={form.bio}
                      onChange={(e) => change('bio', e.target.value)} />
          </div>
          <button type="submit" className="btn btn-primary" disabled={busy}>{busy ? 'Saving...' : 'Save changes'}</button>
        </form>

        <div className="card side photo-side">
          <h2 className="side-title">Photo</h2>
          <Avatar photoUrl={profile.photoUrl} initials={initials(profile.fullName)} className="avatar avatar-big" />
          <input ref={fileRef} type="file" accept="image/png,image/jpeg,image/webp" hidden onChange={upload} />
          <button type="button" className="btn btn-secondary btn-block" onClick={() => fileRef.current.click()}>
            {profile.photoUrl ? 'Change photo' : 'Upload photo'}
          </button>
          <p className="muted small">JPG, PNG or WEBP, up to 5 MB</p>
          <p className="muted small">Public link: /masters/{profile.slug}</p>
        </div>
      </div>
    </>
  )
}

export default ProfilePage
