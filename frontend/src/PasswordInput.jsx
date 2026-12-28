import { useState } from 'react'
import { passwordRules } from './passwordRules.js'

// isNew is for choosing a password. It shows the rules, and ticks each one as it is met.
export default function PasswordInput({ label, value, onChange, isNew }) {
    const [isVisible, setIsVisible] = useState(false)

    function change(e) {
        const isWeak = isNew && !passwordRules.every((rule) => rule.test.test(e.target.value))
        // The browser shows this message and stops the form from being sent.
        e.target.setCustomValidity(isWeak ? 'Your password does not meet every rule yet' : '')
        onChange(e.target.value)
    }

    return (
        <div className="password">
            <label>
                {label}
                <input type={isVisible ? 'text' : 'password'} value={value} onChange={change}
                       maxLength={72} autoComplete={isNew ? 'new-password' : 'current-password'} required />
            </label>
            <button type="button" className="link" aria-pressed={isVisible}
                    onClick={() => setIsVisible(!isVisible)}>
                {isVisible ? 'Hide password' : 'Show password'}
            </button>
            {isNew && (
                <ul className="rules">
                    {passwordRules.map((rule) => (
                        <li key={rule.text} className={rule.test.test(value) ? 'met' : ''}>{rule.text}</li>
                    ))}
                </ul>
            )}
        </div>
    )
}