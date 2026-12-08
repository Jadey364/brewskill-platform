import UserAvatar from '../features/auth/UserAvatar.jsx'
import TruncatedText from './ui/TruncatedText.jsx'
import './userIdentity.css'

export default function UserIdentity({ user, compact = false, large = false }) {
  return <span className={`user-identity${compact ? ' user-identity--compact' : ''}`}>
    <UserAvatar user={user} large={large} />
    <span className="user-identity-text"><strong>{user.fullName || user.username || 'Account'}</strong>
      <TruncatedText className="user-identity-username" value={user.username ? `@${user.username}` : 'Username unavailable'} />
    </span>
  </span>
}
