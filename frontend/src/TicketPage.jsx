import { QRCodeSVG } from 'qrcode.react'
import { useRef, useState } from 'react'
import { cancelBooking } from './api.js'
import { formatPaise, shortDate, time } from './format.js'
import { useBookings } from './useBookings.js'

export default function TicketPage({ bookingId, events, token, onExpired }) {
    const { bookings, setBookings, error } = useBookings(token, onExpired)
    const [cancelError, setCancelError] = useState('')
    const [busy, setBusy] = useState(false)
    const dialog = useRef(null)

    if (error) return <main><p className="error" role="alert">{error}</p></main>
    if (!bookings) return <main><p className="muted">Loading your ticket...</p></main>

    const booking = bookings.find((b) => b.id === bookingId)
    const event = events.find((e) => e.id === booking?.eventId)
    if (!event)
        return <main><p>We could not find that ticket. <a href="#/bookings">See my bookings</a></p></main>

    const canCancel = !booking.cancelledAt && new Date(event.startsAt) > new Date()

    async function cancel() {
        setBusy(true)
        setCancelError('')
        try {
            const cancelled = await cancelBooking(token, booking.id)
            setBookings(bookings.map((b) => (b.id === cancelled.id ? cancelled : b)))
        } catch (e) {
            if (e.status === 401) {
                onExpired()
                return
            }
            setCancelError(e.message)
        }
        setBusy(false)
        dialog.current.close()
    }

    return (
        <main className="ticket-page">
            <a href="#/bookings">Back to my bookings</a>

            <article className="ticket">
                <div className="ticket-main">
                    <p className="when">{shortDate(event.startsAt)}, {time(event.startsAt)}</p>
                    <h1>{event.name}</h1>
                    <p>{event.venue}, {event.city}</p>
                    <dl>
                        <dt>Seats</dt><dd>{booking.seats}</dd>
                        <dt>Paid</dt><dd>{formatPaise(booking.totalPaise)}</dd>
                        <dt>Booked on</dt><dd>{shortDate(booking.createdAt)}</dd>
                    </dl>
                </div>

                <div className="ticket-code">
                    {booking.cancelledAt
                        ? <p className="error"><strong>Cancelled</strong><br />{shortDate(booking.cancelledAt)}</p>
                        : <QRCodeSVG value={booking.id} size={168} marginSize={3} title="Ticket code" />}
                    <p>{booking.id.slice(0, 8).toUpperCase()}</p>
                </div>
            </article>

            {cancelError && <p className="error" role="alert">{cancelError}</p>}

            {!booking.cancelledAt && (
                <div className="ticket-actions">
                    <button className="secondary" onClick={() => window.print()}>Print or save as PDF</button>
                    {canCancel && (
                        <button className="link danger" onClick={() => dialog.current.showModal()}>Cancel booking</button>
                    )}
                </div>
            )}

            <dialog ref={dialog} aria-labelledby="cancel-title">
                <h2 id="cancel-title">Cancel this booking?</h2>
                <p>Seats {booking.seats} will go back on sale straight away. You can't undo this.</p>
                <div className="ticket-actions">
                    <button className="secondary" onClick={() => dialog.current.close()}>Keep my seats</button>
                    <button className="primary danger" disabled={busy} onClick={cancel}>
                        {busy ? 'Cancelling...' : 'Cancel booking'}
                    </button>
                </div>
            </dialog>
        </main>
    )
}