import { useState } from 'react'
import { formatPaise, shortDate, time } from './format.js'
import Poster, { posterColor } from './Poster.jsx'

function Featured({ events }) {
    const [index, setIndex] = useState(0)
    const event = events[index]

    // Goes round in a circle: after the last event comes the first one again.
    function move(step) {
        setIndex((index + step + events.length) % events.length)
    }

    return (
        <section className="featured">
            <button className="arrow previous" aria-label="Previous event" onClick={() => move(-1)}>
                <svg viewBox="0 0 24 24" aria-hidden="true"><path d="M15 5l-7 7 7 7" /></svg>
            </button>
            <button className="arrow next" aria-label="Next event" onClick={() => move(1)}>
                <svg viewBox="0 0 24 24" aria-hidden="true"><path d="M9 5l7 7-7 7" /></svg>
            </button>

            <div className="featured-text">
                <p>{event.category} in {event.city}</p>
                <h1>{event.name}</h1>
                <p>{event.description}</p>
                <a className="primary" href={`#/event/${event.id}`}>See dates and prices</a>
                <div className="dots">
                    {events.map((e, i) => (
                        <button key={e.id} aria-label={`Show ${e.name}`} aria-current={i === index}
                                onClick={() => setIndex(i)} />
                    ))}
                </div>
            </div>
            <div className="featured-art" style={{ background: posterColor(event) }}>
                <Poster event={event} />
            </div>
        </section>
    )
}

export default function HomePage({ events, search, city }) {
    const [category, setCategory] = useState('')
    const categories = [...new Set(events.map((event) => event.category))].sort()
    const text = search.trim().toLowerCase()

    const shown = events.filter((event) =>
        (!category || event.category === category) &&
        (!city || event.city === city) &&
        `${event.name} ${event.venue}`.toLowerCase().includes(text))

    const isFiltering = Boolean(text || city || category)

    return (
        <main>
            {!isFiltering && events.length > 0 && <Featured events={events.slice(0, 4)} />}

            <nav className="chips" aria-label="Categories">
                {['', ...categories].map((name) => (
                    <button key={name} aria-pressed={category === name} onClick={() => setCategory(name)}>
                        {name || 'All events'}
                    </button>
                ))}
            </nav>

            <h2>{category || 'Coming up'}{city && ` in ${city}`}</h2>
            {shown.length === 0 && <p className="muted">Nothing matches. Try another search, city or category.</p>}

            <div key={city + category} className="cards filtered">
                {shown.map((event) => (
                    <a key={event.id} className="card" href={`#/event/${event.id}`}>
                        <Poster event={event} />
                        <p className="when">{shortDate(event.startsAt)}, {time(event.startsAt)}</p>
                        <h3>{event.name}</h3>
                        <p className="muted">{event.venue}, {event.city}</p>
                        <p>From {formatPaise(event.fromPaise)}</p>
                    </a>
                ))}
            </div>
        </main>
    )
}