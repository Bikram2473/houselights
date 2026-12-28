import { useState } from 'react'
import { formatPaise, shortDate, time } from './format.js'
import Poster from './Poster.jsx'
import { useBookings } from './useBookings.js'

function tabOf(booking, event) {
    if (booking.cancelledAt) return 'Cancelled'
    const endsAt = new Date(event.startsAt).getTime() + event.durationMinutes * 60_000
    return endsAt < Date.now() ? 'Past' : 'Upcoming'
}

export default function BookingsPage({ events, token, onExpired }) {
    const { bookings, error } = useBookings(token, onExpired)
    const [tab, setTab] = useState('Upcoming')

    const all = (bookings ?? [])
        .map((booking) => ({ booking, event: events.find((e) => e.id === booking.eventId) }))
        .filter(({ event }) => event)
    const shown = all.filter(({ booking, event }) => tabOf(booking, event) === tab)

    return (
        <main className="bookings">
            <h1>My bookings</h1>

            <nav className="chips" aria-label="Bookings">
                {['Upcoming', 'Past', 'Cancelled'].map((name) => (
                    <button key={name} aria-pressed={tab === name} onClick={() => setTab(name)}>{name}</button>
                ))}
            </nav>

            {error && <p className="error" role="alert">{error}</p>}
            {!bookings && !error && <p className="muted">Loading your bookings...</p>}
            {bookings && shown.length === 0 && (
                <p>No {tab.toLowerCase()} bookings. <a href="#/">Find something to see</a></p>
            )}

            {shown.map(({ booking, event }) => (
                <a key={booking.id} className="booking-card" href={`#/ticket/${booking.id}`}>
                    <Poster event={event} />
                    <div>
                        <p className="when">{shortDate(event.startsAt)}, {time(event.startsAt)}</p>
                        <h2>{event.name}</h2>
                        <p>{event.venue}, {event.city}</p>
                        <p>Seats {booking.seats}</p>
                    </div>
                    <p className="price">{formatPaise(booking.totalPaise)}</p>
                </a>
            ))}
        </main>
    )
}