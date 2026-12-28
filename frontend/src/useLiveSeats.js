import { useEffect, useState } from 'react'

// Marks the seats that just changed, so the seat map can animate only those.
function markChanges(oldSeats, newSeats) {
    const oldStatus = new Map(oldSeats?.map((seat) => [seat.id, seat.status]))
    return newSeats.map((seat) => {
        const before = oldStatus.get(seat.id)
        if (!before || before === seat.status) return seat
        if (before === 'AVAILABLE') return { ...seat, change: 'just-taken' }
        if (seat.status === 'AVAILABLE') return { ...seat, change: 'just-freed' }
        return seat
    })
}

// The server sends the seats at least every 10 seconds. Silence for this long means the connection is dead.
const MAX_SILENCE = 25_000

// Keeps a connection open. The server sends all the seats at the start, and again on every change.
export function useLiveSeats(eventId, isPaused) {
    const [seats, setSeats] = useState(null)
    const [connection, setConnection] = useState('connecting')

    useEffect(() => {
        if (isPaused) return
        let source
        let timer

        function reconnect() {
            source.close()
            setConnection('lost')
            clearTimeout(timer)
            timer = setTimeout(connect, 3000)
        }

        function connect() {
            source = new EventSource(`/api/events/${eventId}/live`)
            timer = setTimeout(reconnect, MAX_SILENCE)
            source.onerror = reconnect
            source.onmessage = (message) => {
                clearTimeout(timer)
                timer = setTimeout(reconnect, MAX_SILENCE)
                const newSeats = JSON.parse(message.data)
                setSeats((oldSeats) => markChanges(oldSeats, newSeats))
                setConnection('live')
            }
        }

        connect()
        return () => {
            source.close()
            clearTimeout(timer)
        }
    }, [eventId, isPaused])

    return { seats, connection }
}