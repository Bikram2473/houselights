import { useCallback, useEffect, useRef, useState } from 'react'
import { getEvents, getProfile, releaseHold } from './api.js'
import AuthPage from './AuthPage.jsx'
import BookingsPage from './BookingsPage.jsx'
import CheckoutPage from './CheckoutPage.jsx'
import EventPage from './EventPage.jsx'
import Footer from './Footer.jsx'
import Header from './Header.jsx'
import HelpPage from './HelpPage.jsx'
import HomePage from './HomePage.jsx'
import ProfilePage from './ProfilePage.jsx'
import SeatsPage from './SeatsPage.jsx'
import TicketPage from './TicketPage.jsx'

export default function App() {
  const [page, setPage] = useState(window.location.hash)
  const [token, setToken] = useState(() => sessionStorage.getItem('token'))
  const [user, setUser] = useState(null)
  const [userError, setUserError] = useState('')
  const [hold, setHold] = useState(() => JSON.parse(sessionStorage.getItem('hold')))
  const [events, setEvents] = useState(null)
  const [error, setError] = useState('')
  const [search, setSearch] = useState('')
  const [city, setCity] = useState('')
  const [selectedIds, setSelectedIds] = useState([])
  const lastPage = useRef('#/')

  useEffect(() => {
    getEvents().then(setEvents).catch((e) => setError(e.message))
  }, [])

  useEffect(() => {
    const onChange = () => {
      setPage(window.location.hash)
      window.scrollTo(0, 0)
    }
    window.addEventListener('hashchange', onChange)
    return () => window.removeEventListener('hashchange', onChange)
  }, [])

  // Remember where the person was, so login can take them back there.
  useEffect(() => {
    if (page !== '#/login') lastPage.current = page || '#/'
  }, [page])

  // Keep the hold after a refresh, so the countdown carries on.
  const saveHold = useCallback((newHold) => {
    if (newHold) sessionStorage.setItem('hold', JSON.stringify(newHold))
    else sessionStorage.removeItem('hold')
    setHold(newHold)
  }, [])

  const forgetToken = useCallback(() => {
    sessionStorage.removeItem('token')
    setToken(null)
    setUser(null)
    saveHold(null)
  }, [saveHold])

  useEffect(() => {
    if (!token) return
    let isCurrent = true
    setUserError('')
    getProfile(token)
        .then((profile) => { if (isCurrent) setUser(profile) })
        .catch((e) => {
          if (!isCurrent) return
          if (e.status === 401) forgetToken()
          else setUserError(e.message)
        })
    return () => { isCurrent = false } // ignore a late answer for an old login
  }, [token, forgetToken])

  // The server said the login is over: ask the person to log in again.
  const onExpired = useCallback(() => {
    forgetToken()
    window.location.hash = '#/login'
  }, [forgetToken])

  function logIn(newToken) {
    sessionStorage.setItem('token', newToken)
    setToken(newToken)
    window.location.hash = lastPage.current
  }

  function logOut() {
    if (hold) releaseHold(token, hold.id).catch(() => {})
    forgetToken()
    setSelectedIds([])
    window.location.hash = '#/'
  }

  // Changes the page and the hold together, so no page ever sees one without the other.
  function goTo(newPage, newHold) {
    saveHold(newHold)
    setPage(newPage)
    window.location.hash = newPage
  }

  function onPaid(bookingId) {
    setSelectedIds([])
    goTo(`#/ticket/${bookingId}`, null)
  }

  // Searching from any page takes you back to the home page.
  function goHomeAnd(change) {
    return (value) => {
      change(value)
      window.location.hash = '#/'
    }
  }

  function currentPage() {
    // '#/event/123/seats' -> ['#', 'event', '123', 'seats']
    const [, section, id, part] = page.split('/')
    const needsLogin = ['checkout', 'bookings', 'ticket', 'profile'].includes(section)
    if (section === 'login' || (needsLogin && !token)) return <AuthPage onLogIn={logIn} />
    if (section === 'help') return <HelpPage />
    if (section === 'profile') {
      if (userError) return <main><p className="error" role="alert">{userError}</p></main>
      if (!user) return <main><p className="muted">Loading your profile...</p></main>
      return <ProfilePage user={user} token={token} onUser={setUser} onExpired={onExpired} />
    }
    if (error) return <main><p className="error" role="alert">{error}</p></main>
    if (!events) {
      return (
          <main aria-label="Loading events">
            <div className="cards">
              {[1, 2, 3, 4, 5].map((n) => <div key={n} className="skeleton" />)}
            </div>
          </main>
      )
    }

    if (section === 'bookings') return <BookingsPage events={events} token={token} onExpired={onExpired} />
    if (section === 'ticket') {
      return <TicketPage bookingId={id} events={events} token={token} onExpired={onExpired} />
    }
    if (section === 'checkout') {
      return <CheckoutPage hold={hold} event={events.find((e) => e.id === hold?.eventId)}
                           token={token} onPaid={onPaid} onExpired={onExpired} />
    }
    if (section !== 'event') return <HomePage events={events} search={search} city={city} />

    const event = events.find((e) => e.id === id)
    if (!event) return <main><p>We could not find that event. <a href="#/">See all events</a></p></main>
    if (part !== 'seats') return <EventPage event={event} />
    return <SeatsPage key={event.id} event={event} token={token}
                      hold={hold} onHeld={(newHold) => goTo('#/checkout', newHold)}
                      onReleased={() => saveHold(null)}
                      selectedIds={selectedIds} onSelect={setSelectedIds} onExpired={onExpired} />
  }

  const cities = [...new Set((events ?? []).map((event) => event.city))].sort()

  return (
      <>
        <Header search={search} onSearch={goHomeAnd(setSearch)}
                city={city} cities={cities} onCity={goHomeAnd(setCity)}
                isLoggedIn={Boolean(token)} user={user} onLogOut={logOut} />
        {currentPage()}
        <Footer />
      </>
  )
}