import { useEffect, useState } from "react"
import { getEvents } from "./api.js"
import { day, dayAndTime, month } from "./format.js"

export default function EventList() {
    const [events, setEvents] = useState(null)
    const [error, setError] = useState('')

    useEffect(() => {
        getEvents().then(setEvents).catch((e) => setError(e.message))
    }, [])

    return (
        <main>
            <h1>Pick a night out</h1>
            {error && <p className="error" role="alert">{error}</p>}
            {!events && !error && <p className="muted">Loading events...</p>}

            <div className="events">
                {events?.map((event) => (
                    <a key={event.id} className="ticket" href={`#/event/${event.id}`}>
                        <div className="date">
                            <strong>{day(event.startsAt)}</strong>
                            {month(event.startsAt)}
                        </div>
                        <div>
                            <h2>{event.name}</h2>
                            <p>{event.venue}</p>
                            <p className="muted">{dayAndTime(event.startsAt)}</p>
                        </div>
                    </a>
                ))}
            </div>
        </main>
    )
}