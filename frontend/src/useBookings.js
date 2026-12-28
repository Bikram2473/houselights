import { useEffect, useState } from 'react'
import { getBookings } from './api.js'

// Loads the person's bookings. Used by the bookings list and by the ticket page.
export function useBookings(token, onExpired) {
    const [bookings, setBookings] = useState(null)
    const [error, setError] = useState('')

    useEffect(() => {
        getBookings(token).then(setBookings).catch((e) => {
            if (e.status === 401) onExpired()
            else setError(e.message)
        })
    }, [token, onExpired])

    return { bookings, setBookings, error }
}