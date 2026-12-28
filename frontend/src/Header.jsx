import AccountMenu from './AccountMenu.jsx'
import ThemeToggle from './ThemeToggle.jsx'

export default function Header({ search, onSearch, city, cities, onCity, isLoggedIn, user, onLogOut }) {
    return (
        <header>
            <div className="bar">
                <a className="logo" href="#/">House<span>lights</span></a>
                <input className="search" type="search" placeholder="Search events or venues"
                       aria-label="Search events or venues"
                       value={search} onChange={(e) => onSearch(e.target.value)} />
                <div className="city">
                    <svg className="pin" viewBox="0 0 24 24" aria-hidden="true">
                        <path d="M12 21s7-6.2 7-11.5a7 7 0 1 0-14 0C5 14.8 12 21 12 21zM12 12a2.5 2.5 0 1 0 0-5 2.5 2.5 0 0 0 0 5z" />
                    </svg>
                    <select aria-label="City" value={city} onChange={(e) => onCity(e.target.value)}>
                        <option value="">All cities</option>
                        {cities.map((name) => <option key={name}>{name}</option>)}
                    </select>
                    <svg className="chevron" viewBox="0 0 24 24" aria-hidden="true"><path d="M6 9l6 6 6-6" /></svg>
                </div>
                <ThemeToggle />
                {isLoggedIn
                    ? <AccountMenu user={user} onLogOut={onLogOut} />
                    : <a className="secondary" href="#/login">Log in</a>}
            </div>
        </header>
    )
}