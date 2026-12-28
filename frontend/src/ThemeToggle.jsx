import { useState } from 'react'

export default function ThemeToggle() {
    const [theme, setTheme] = useState(document.documentElement.dataset.theme)
    const other = theme === 'dark' ? 'light' : 'dark'

    function toggle() {
        document.documentElement.dataset.theme = other
        localStorage.setItem('theme', other)
        setTheme(other)
    }

    return (
        <button className="icon-button" aria-label={`Switch to ${other} mode`}
                title={`Switch to ${other} mode`} onClick={toggle}>
            <svg viewBox="0 0 24 24" aria-hidden="true">
                {theme === 'dark'
                    ? <path d="M12 8a4 4 0 1 0 0 8 4 4 0 0 0 0-8zM12 2v2M12 20v2M2 12h2M20 12h2M5 5l1.4 1.4M17.6 17.6 19 19M19 5l-1.4 1.4M6.4 17.6 5 19" />
                    : <path d="M20 14.5A8.5 8.5 0 0 1 9.5 4a8.5 8.5 0 1 0 10.5 10.5z" />}
            </svg>
        </button>
    )
}