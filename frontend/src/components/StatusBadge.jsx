import { STATUS_LABELS } from '../utils.js'

function StatusBadge({ status }) {
  return <span className={'status ' + status.toLowerCase()}>{STATUS_LABELS[status] || status}</span>
}

export default StatusBadge
