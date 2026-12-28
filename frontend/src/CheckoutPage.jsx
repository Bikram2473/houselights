import { useEffect, useState } from "react"
import { payForHold } from "./api.js"
import { formatPaise, shortDate, time } from "./format.js"

export default function CheckoutPage({ hold, event, token, onPaid, onExpired }) {
    const [now, setNow] = useState(() => Date.now())
    const [error, setError] = useState('')
    const [busy, setBusy] = useState(false)

    useEffect(() => {
        const timer = setInterval(() => setNow(Date.now()), 1000)
        return () => clearInterval(timer)
    }, [])

    if(!hold || !event) {
        return (
            <main className="checkout">
                <h1>Nothing to pay for</h1>
                <p>You have no seats on hold. <a href="#/">See all events</a></p>
            </main>
        )
    }

    const secondsLeft = Math.max(0, Math.ceil((hold.endsAt - now) / 1000))
    const clock = `${Math.floor(secondsLeft / 60)}:${String(secondsLeft % 60).padStart(2, '0')}`
    const isOver = secondsLeft === 0

    async function pay() {
        setBusy(true)
        setError('')

        try {
            const { id } = await payForHold(token, hold.id)
            onPaid()
        } catch(e) {
            if(e.status === 401) {
                onExpired()
                return
            }

            setError(e.message)
            setBusy(false)
        }
    }

    return (
        <main className="checkout">
            <h1>Review and pay</h1>

            <div className={`countdown ${secondsLeft <= 60 ? 'hurry' : ''}`}>
                <span>{isOver ? 'Your hold has ended' : 'Seats held for you'}</span>
                <strong>{clock}</strong>
            </div>

            <aside>
                <h2>{event.name}</h2>
                <p className="muted">
                    {event.venue}, {event.city}<br />
                    {shortDate(event.startsAt)}, {time(event.startsAt)}
                </p>
                <ul>
                    {hold.seats.map((seat) => (
                        <li key={seat.label}>
                            <span>Seat {seat.label}</span>
                            <span>{formatPaise(seat.pricePaise)}</span>
                        </li>
                    ))}
                </ul>
                <div className="total">
                    <span>Total</span>
                    <strong>{formatPaise(hold.totalPaise)}</strong>
                </div>
                {error && <p className="error" role="alert">{error}</p>}
                {!isOver && (
                    <button className="primary" disabled={busy} onClick={pay}>
                        {busy ? 'Paying...' : `Pay ${formatPaise(hold.totalPaise)}`}
                    </button>
                )}
                <p className="muted">This is a test payment. No money is taken.</p>
            </aside>

            <a href={`#/event/${event.id}/seats`}>{isOver ? 'Pick seats again' : 'Change seats'}</a>
        </main>
    )
}