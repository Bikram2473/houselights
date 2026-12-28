import { useEffect, useState } from 'react'

const SECONDS_BETWEEN_CODES = 60

// Asks for the emailed code. children can add more fields, such as a new password.
export default function CodeForm({ intro, button, onSubmit, onResend, onBack, children }) {
    const [code, setCode] = useState('')
    const [error, setError] = useState('')
    const [busy, setBusy] = useState(false)
    const [secondsLeft, setSecondsLeft] = useState(SECONDS_BETWEEN_CODES)

    useEffect(() => {
        const timer = setInterval(() => setSecondsLeft((seconds) => Math.max(0, seconds - 1)), 1000)
        return () => clearInterval(timer)
    }, [])

    async function submit(event) {
        event.preventDefault()
        setError('')
        setBusy(true)
        try {
            await onSubmit(code)
        } catch (e) {
            setError(e.message)
            setBusy(false)
        }
    }

    async function resend() {
        setError('')
        setBusy(true)
        try {
            await onResend()
            setCode('')
            setSecondsLeft(SECONDS_BETWEEN_CODES)
        } catch (e) {
            setError(e.message)
        }
        setBusy(false)
    }

    return (
        <main className="auth">
            <h1>Check your email</h1>
            <p>{intro} If you can't see it, look in your spam folder.</p>
            <form onSubmit={submit}>
                <label>
                    Code
                    <input className="code" value={code} onChange={(e) => setCode(e.target.value.replace(/\D/g, ''))}
                           inputMode="numeric" autoComplete="one-time-code" maxLength={6}
                           pattern="[0-9]{6}" title="Enter the 6 digits from the email" autoFocus required />
                </label>
                {children}
                {error && <p className="error" role="alert">{error}</p>}
                <button className="primary" disabled={busy}>{busy ? 'Please wait...' : button}</button>
                <button type="button" className="link" disabled={busy || secondsLeft > 0} onClick={resend}>
                    {secondsLeft > 0 ? `Send a new code in ${secondsLeft}s` : 'Send a new code'}
                </button>
                <button type="button" className="link" onClick={onBack}>Use a different email</button>
            </form>
        </main>
    )
}