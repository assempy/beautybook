import { Link } from 'react-router-dom'

const CLIENT_STEPS = [
  ['Find a master', 'Search by name, service or district and filter by category.'],
  ['Choose a free time', 'You see only free slots. Pick a service and a time that suits you.'],
  ['Send a request', 'The master confirms it. A reminder comes 24 hours before.'],
  ['Change plans yourself', 'Cancel or reschedule in My bookings up to 12 hours before the start.']
]

const MASTER_STEPS = [
  ['Turn on master mode', 'Use the same account. Add your category, district and a short bio.'],
  ['Add services and hours', 'Set prices, durations, working hours and days off.'],
  ['Confirm requests', 'New requests appear on your dashboard. Confirm or decline in one click.'],
  ['No double booking', 'A taken slot disappears for everyone else automatically.']
]

function Steps({ title, steps }) {
  return (
    <div className="card how-col">
      <h2 className="side-title">{title}</h2>
      {steps.map(([name, text], i) => (
        <div className="how-step" key={name}>
          <span className="how-num">{i + 1}</span>
          <div>
            <div className="svc-name">{name}</div>
            <p className="muted small">{text}</p>
          </div>
        </div>
      ))}
    </div>
  )
}

function HowItWorksPage() {
  return (
    <>
      <h1 className="hero">How BeautyBook works</h1>
      <p className="muted lead">
        One account for booking and for working as a master. No more booking in chats and paper notebooks.
      </p>
      <div className="how-grid">
        <Steps title="For clients" steps={CLIENT_STEPS} />
        <Steps title="For masters" steps={MASTER_STEPS} />
      </div>
      <div className="actions">
        <Link className="btn btn-primary" to="/">Find a master</Link>
        <Link className="btn btn-secondary" to="/register?master=1">I am a master</Link>
      </div>
    </>
  )
}

export default HowItWorksPage
