import { useState } from 'react'
import { forgotPassword, login, resetPassword, signup, verifySignup } from './api.js'
import CodeForm from './CodeForm.jsx'
import PasswordInput from './PasswordInput.jsx'

const titles = { login: 'Log in', signup: 'Create your account', forgot: 'Reset your password' }
const buttons = { login: 'Log in', signup: 'Email me a code', forgot: 'Email me a code' }

export default function AuthPage({ onLogIn }) {
    const [mode, setMode] = useState('login')
    const [codeId, setCodeId] = useState(null) // set once a code has been emailed
    const [name, setName] = useState('')
    const [email, setEmail] = useState('')
    const [password, setPassword] = useState('')
    const [error, setError] = useState('')
    const [busy, setBusy] = useState(false)

    async function sendCode() {
        if (mode === 'signup') setCodeId((await signup(name, email, password)).signupId)
        else setCodeId((await forgotPassword(email)).resetId)
    }

    async function submitCode(code) {
        const { token } = mode === 'signup'
            ? await verifySignup(codeId, code)
            : await resetPassword(codeId, code, password)
        onLogIn(token)
    }

    async function submit(event) {
        event.preventDefault()
        setError('')
        setBusy(true)
        try {
            if (mode === 'login') onLogIn((await login(email, password)).token)
            else await sendCode()
        } catch (e) {
            setError(e.message)
        }
        setBusy(false)
    }

    function switchTo(newMode) {
        setMode(newMode)
        setPassword('')
        setError('')
    }

    if (codeId) {
        return (
            <CodeForm intro={mode === 'signup'
                ? `We sent a 6-digit code to ${email}.`
                : `If ${email} has an account, we sent it a 6-digit code.`}
                      button={mode === 'signup' ? 'Create account' : 'Save new password'}
                      onSubmit={submitCode} onResend={sendCode} onBack={() => setCodeId(null)}>
                {mode === 'forgot' && (
                    <PasswordInput label="New password" value={password} onChange={setPassword} isNew />
                )}
            </CodeForm>
        )
    }

    return (
        <main className="auth">
            <h1>{titles[mode]}</h1>
            <form onSubmit={submit}>
                {mode === 'signup' && (
                    <label>
                        Name
                        <input value={name} onChange={(e) => setName(e.target.value)}
                               pattern=".*\S.*" title="Enter your name" maxLength={100} autoComplete="name" required />
                    </label>
                )}
                <label>
                    Email
                    <input type="email" value={email} onChange={(e) => setEmail(e.target.value)}
                           pattern=".+@.+\..+" title="Enter a full email address, such as asha@gmail.com"
                           maxLength={255} autoComplete="email" required />
                </label>
                {mode !== 'forgot' && (
                    <PasswordInput key={mode} label="Password" value={password} onChange={setPassword}
                                   isNew={mode === 'signup'} />
                )}

                {error && <p className="error" role="alert">{error}</p>}
                <button className="primary" disabled={busy}>{busy ? 'Please wait...' : buttons[mode]}</button>
                {mode === 'login' && (
                    <button type="button" className="link" onClick={() => switchTo('forgot')}>Forgot your password?</button>
                )}
                <button type="button" className="link"
                        onClick={() => switchTo(mode === 'login' ? 'signup' : 'login')}>
                    {mode === 'login' ? 'Create a new account' : 'Back to log in'}
                </button>
            </form>
        </main>
    )
}