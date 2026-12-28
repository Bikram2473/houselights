import { useState } from 'react'
import { changePassword, renameProfile } from './api.js'
import { monthAndYear } from './format.js'
import PasswordInput from './PasswordInput.jsx'

// A form that shows "Saving...", then either a success message or the error.
function SettingsForm({ title, button, done, onSave, onExpired, children }) {
    const [message, setMessage] = useState('')
    const [error, setError] = useState('')
    const [busy, setBusy] = useState(false)

    async function submit(event) {
        event.preventDefault()
        setMessage('')
        setError('')
        setBusy(true)
        try {
            await onSave()
            setMessage(done)
        } catch (e) {
            if (e.status === 401) {
                onExpired()
                return
            }
            setError(e.message)
        }
        setBusy(false)
    }

    return (
        <form onSubmit={submit}>
            <h2>{title}</h2>
            {children}
            {error && <p className="error" role="alert">{error}</p>}
            {message && <p className="success" role="status">{message}</p>}
            <button className="primary" disabled={busy}>{busy ? 'Saving...' : button}</button>
        </form>
    )
}

export default function ProfilePage({ user, token, onUser, onExpired }) {
    const [name, setName] = useState(user.name)
    const [current, setCurrent] = useState('')
    const [next, setNext] = useState('')

    async function saveName() {
        const saved = await renameProfile(token, name)
        onUser(saved)
        setName(saved.name)
    }

    async function savePassword() {
        await changePassword(token, current, next)
        setCurrent('')
        setNext('')
    }

    return (
        <main className="narrow">
            <div className="profile-top">
                <span className="avatar large" aria-hidden="true">{user.name[0].toUpperCase()}</span>
                <div>
                    <h1>{user.name}</h1>
                    <p className="muted">Member since {monthAndYear(user.createdAt)}</p>
                </div>
            </div>

            <SettingsForm title="Your details" button="Save changes" done="Your details are saved."
                          onSave={saveName} onExpired={onExpired}>
                <label>
                    Name
                    <input value={name} onChange={(e) => setName(e.target.value)}
                           pattern=".*\S.*" title="Enter your name" maxLength={100} autoComplete="name" required />
                </label>
                <label>
                    Email
                    <input type="email" value={user.email} autoComplete="email" disabled />
                </label>
            </SettingsForm>

            <SettingsForm title="Password" button="Change password" done="Your password is changed."
                          onSave={savePassword} onExpired={onExpired}>
                <PasswordInput label="Current password" value={current} onChange={setCurrent} />
                <PasswordInput label="New password" value={next} onChange={setNext} isNew />
            </SettingsForm>
        </main>
    )
}