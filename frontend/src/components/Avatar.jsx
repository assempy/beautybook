import { imageUrl } from '../api.js'

function Avatar({ photoUrl, initials, className = '' }) {
  if (photoUrl) {
    return <img className={'photo ' + className} src={imageUrl(photoUrl)} alt={initials} />
  }
  return <div className={'photo ' + className}>{initials}</div>
}

export default Avatar
