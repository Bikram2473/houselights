import { useEffect, useState } from 'react'
import { createHold, releaseHold } from './api.js'
import { formatPaise, shortDate, time } from './format.js'
import SeatMap from './SeatMap.jsx'
import { useLiveSeats } from './useLiveSeats.js'

const MAX_SEATS = 6

const connectionText = {
    connecting: 'Connecting...',
    live: 'Live: seats update by themselves',
    lost: 'Connection lost. Trying again...',
}

export default function SeatsPage({ event, token, hold, onHeld, onReleased, selectedIds, onSelect, onExpired }) {
    const { seats, connection } = useLiveSeats(event.id, Boolean(hold))
    const [message, setMessage] = useState('')
    const [busy, setBusy] = useState(false)

    useEffect(() => {
        // Coming back from checkout means choosing again, so let go of the old seats first.
        if (hold) releaseHold(token, hold.id).catch(() => {}).then(onReleased)
        // eslint-disable-next-line react-hooks/exhaustive-deps
    }, [hold?.id])

    const chosen = (seats ?? []).filter((seat) => selectedIds.includes(seat.id))
    // While our own hold is being made, the live update shows our seats as held. Keep them picked.
    const picked = chosen.filter((seat) => busy || seat.status === 'AVAILABLE')
    const lost = chosen.filter((seat) => !picked.includes(seat)).map((seat) => seat.row + seat.number)
    const total = picked.reduce((sum, seat) => sum + seat.pricePaise, 0)
    const notice = message || (lost.length > 0 && `Someone else just took ${lost.join(', ')}.`)

    function toggle(seat) {
        setMessage('')
        const pickedIds = picked.map((p) => p.id)
        if (pickedIds.includes(seat.id)) {
            onSelect(pickedIds.filter((id) => id !== seat.id))
        } else if (pickedIds.length === MAX_SEATS) {
            setMessage(`You can book up to ${MAX_SEATS} seats at a time`)
        } else {
            onSelect([...pickedIds, seat.id])
        }
    }

    async function holdSeats() {
        if (!token) {
            window.location.hash = '#/login'
            return
        }
        setBusy(true)
        setMessage('')
        try {
            const { id, secondsLeft } = await createHold(token, event.id, picked.map((seat) => seat.id))
            onHeld({
                id,
                eventId: event.id,
                seats: picked.map((seat) => ({ label: seat.row + seat.number, pricePaise: seat.pricePaise })),
                totalPaise: total,
                endsAt: Date.now() + secondsLeft * 1000,
            })
        } catch (e) {
            if (e.status === 401) {
                onExpired()
                return
            }
            setMessage(e.message)
            setBusy(false)
        }
    }

    return (
        <main className="booking">
            <div className="booking-title">
                <a href={`#/event/${event.id}`}>Back to event</a>
                <h1>Choose your seats</h1>
                <p className="muted">
                    {event.name}, {shortDate(event.startsAt)}, {time(event.startsAt)}
                </p>
                <p className={`connection ${connection}`} role="status">{connectionText[connection]}</p>
            </div>

            {seats
                ? <SeatMap seats={seats} front={event.category === 'Movies' ? 'Screen' : 'Stage'}
                           selectedIds={picked.map((seat) => seat.id)} onToggle={toggle} />
                : <p className="muted">Loading seats...</p>}

            <aside className="order">
                <h2>Your order</h2>
                {picked.length === 0 && <p className="muted">Pick up to {MAX_SEATS} seats on the map.</p>}
                <ul>
                    {picked.map((seat) => (
                        <li key={seat.id}>
                            <span>Seat {seat.row}{seat.number}</span>
                            <span>{formatPaise(seat.pricePaise)}</span>
                            <button className="link" aria-label={`Remove seat ${seat.row}${seat.number}`}
                                    onClick={() => toggle(seat)}>Remove</button>
                        </li>
                    ))}
                </ul>
                <div className="total">
                    <span>Total</span>
                    <strong>{formatPaise(total)}</strong>
                </div>
                {notice && <p className="error" role="alert">{notice}</p>}
                <button className="primary" disabled={!picked.length || busy} onClick={holdSeats}>
                    {busy ? 'Holding your seats...' : token ? 'Hold seats and pay' : 'Log in to book'}
                </button>
            </aside>
        </main>
    )
}