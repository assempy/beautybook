import { useEffect, useState } from 'react'
import { api } from '../../api.js'
import ConfirmDialog from '../../components/ConfirmDialog.jsx'
import EmptyState from '../../components/EmptyState.jsx'
import Loading from '../../components/Loading.jsx'
import Modal from '../../components/Modal.jsx'
import { useToast } from '../../components/Toast.jsx'
import { formatPrice } from '../../utils.js'

const EMPTY = { name: '', durationMin: 60, priceKzt: '' }

// Services and prices: create, edit, delete
function ServicesPage() {
  const showToast = useToast()
  const [services, setServices] = useState(null)
  const [editing, setEditing] = useState(null)
  const [form, setForm] = useState(EMPTY)
  const [deleting, setDeleting] = useState(null)
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  function load() {
    api.masterServices().then(setServices).catch((e) => showToast(e.message, 'error'))
  }

  useEffect(load, [])

  function open(service) {
    setEditing(service || 'new')
    setForm(service ? { name: service.name, durationMin: service.durationMin, priceKzt: service.priceKzt } : EMPTY)
    setError('')
  }

  async function save() {
    setBusy(true)
    setError('')
    const data = { name: form.name, durationMin: Number(form.durationMin), priceKzt: Number(form.priceKzt) }
    try {
      if (editing === 'new') {
        await api.createService(data)
        showToast('Service added')
      } else {
        await api.updateService(editing.id, data)
        showToast('Service updated')
      }
      setEditing(null)
      load()
    } catch (e) {
      setError(e.message)
    } finally {
      setBusy(false)
    }
  }

  async function remove() {
    setBusy(true)
    try {
      await api.deleteService(deleting.id)
      showToast('Service deleted')
      setDeleting(null)
      load()
    } catch (e) {
      showToast(e.message, 'error')
    } finally {
      setBusy(false)
    }
  }

  if (!services) {
    return <Loading />
  }

  return (
    <>
      <div className="page-head">
        <h1>Services and prices</h1>
        <button type="button" className="btn btn-primary" onClick={() => open(null)}>+ Add service</button>
      </div>

      {services.length === 0 && (
        <EmptyState title="No services yet" text="Add your first service so that clients can book you">
          <button type="button" className="btn btn-primary btn-sm" onClick={() => open(null)}>Add service</button>
        </EmptyState>
      )}

      <div className="svc-grid">
        {services.map((s) => (
          <div className="card svc-card" key={s.id}>
            <div className="svc-name">{s.name}</div>
            <div className="muted small">{s.durationMin} min</div>
            <div className="price svc-price">{formatPrice(s.priceKzt)}</div>
            <div className="bk-btns">
              <button type="button" className="btn btn-secondary btn-sm" onClick={() => open(s)}>Edit</button>
              <button type="button" className="btn btn-danger btn-sm" onClick={() => setDeleting(s)}>Delete</button>
            </div>
          </div>
        ))}
      </div>

      {editing && (
        <Modal
          title={editing === 'new' ? 'Add service' : 'Edit service'}
          onClose={() => setEditing(null)}
          footer={
            <>
              <button type="button" className="btn btn-secondary" onClick={() => setEditing(null)}>Back</button>
              <button type="button" className="btn btn-primary" onClick={save} disabled={busy}>
                {busy ? 'Saving...' : 'Save'}
              </button>
            </>
          }
        >
          {error && <p className="form-error">{error}</p>}
          <div className="field">
            <label htmlFor="sname">Service name</label>
            <input id="sname" className="input" placeholder="Women's haircut" value={form.name}
                   onChange={(e) => setForm({ ...form, name: e.target.value })} autoFocus />
          </div>
          <div className="form-grid">
            <div className="field">
              <label htmlFor="sdur">Duration</label>
              <select id="sdur" className="input" value={form.durationMin}
                      onChange={(e) => setForm({ ...form, durationMin: e.target.value })}>
                {[15, 30, 45, 60, 75, 90, 105, 120, 150, 180, 240].map((m) => (
                  <option key={m} value={m}>{m} min</option>
                ))}
              </select>
            </div>
            <div className="field">
              <label htmlFor="sprice">Price, KZT</label>
              <input id="sprice" type="number" min="500" step="500" className="input" placeholder="8000" value={form.priceKzt}
                     onChange={(e) => setForm({ ...form, priceKzt: e.target.value })} />
            </div>
          </div>
        </Modal>
      )}

      {deleting && (
        <ConfirmDialog
          title="Delete service?"
          text={`"${deleting.name}" will disappear from your page. Existing bookings stay as they are.`}
          confirmLabel="Delete"
          danger
          busy={busy}
          onCancel={() => setDeleting(null)}
          onConfirm={remove}
        />
      )}
    </>
  )
}

export default ServicesPage
