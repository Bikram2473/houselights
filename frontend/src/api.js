async function request(path, { token, method = 'GET', body } = {}) {
    const headers = {}
    if (token) headers.Authorization = `Bearer ${token}`
    if (body) headers['Content-Type'] = 'application/json'

    let response
    try {
        response = await fetch(`/api${path}`, {
            method,
            headers,
            body: body ? JSON.stringify(body) : undefined,
        })
    } catch {
        throw new Error('Could not reach the server')
    }

    const data = await response.json().catch(() => null)
    if (!response.ok) {
        const error = new Error(data?.detail || 'Could not reach the server')
        error.status = response.status
        throw error
    }

    return data
}

export const signup = (name, email, password) =>
    request('/auth/signup', { method: 'POST', body: { name, email, password } })

export const verifySignup = (signupId, code) =>
    request('/auth/verify', { method: 'POST', body: { signupId, code } })

export const forgotPassword = (email) =>
    request('/auth/forgot', { method: 'POST', body: { email } })

export const resetPassword = (resetId, code, newPassword) =>
    request('/auth/reset', { method: 'POST', body: { resetId, code, newPassword } })

export const login = (email, password) =>
    request('/auth/login', { method: 'POST', body: { email, password } })

export const getEvents = () => request('/events')

export const createHold = (token, eventId, seatIds) =>
    request('/holds', { token, method: 'POST', body: { eventId, seatIds } })

export const releaseHold = (token, holdId) =>
    request(`/holds/${holdId}`, { token, method: 'DELETE' })

export const payForHold = (token, holdId) =>
    request('/bookings', { token, method: 'POST', body: { holdId } })

export const getBookings = (token) => request('/me/bookings', { token })

export const getProfile = (token) => request('/me', { token })

export const renameProfile = (token, name) => request('/me', { token, method: 'PATCH', body: { name } })

export const changePassword = (token, currentPassword, newPassword) => request('/me/password', { token, method: 'POST', body: { currentPassword, newPassword } })

export const cancelBooking = (token, bookingId) => request(`/me/bookings/${bookingId}/cancel`, { token, method: 'POST' })