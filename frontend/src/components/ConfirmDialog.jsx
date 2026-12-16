import Modal from './Modal.jsx'

function ConfirmDialog({ title, text, confirmLabel = 'Yes', danger, busy, onConfirm, onCancel }) {
  return (
    <Modal
      title={title}
      onClose={onCancel}
      footer={
        <>
          <button type="button" className="btn btn-secondary" onClick={onCancel}>Back</button>
          <button type="button" className={'btn ' + (danger ? 'btn-danger-solid' : 'btn-primary')}
                  onClick={onConfirm} disabled={busy}>
            {busy ? 'Please wait...' : confirmLabel}
          </button>
        </>
      }
    >
      <p>{text}</p>
    </Modal>
  )
}

export default ConfirmDialog
