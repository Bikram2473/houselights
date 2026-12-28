const rupees = new Intl.NumberFormat('en-IN', {
    style: 'currency', currency: 'INR', maximumFractionDigits: 0,
})

export function formatPaise(paise) {
    return rupees.format(paise / 100)
}

function formatDate(isoDate, options) {
    return new Date(isoDate).toLocaleString('en-IN', { timeZone: 'Asia/Kolkata', ...options })
}

export const shortDate = (isoDate) => formatDate(isoDate, {
    weekday: 'short', day: 'numeric', month: 'short',
})

export const monthAndYear = (isoDate) => formatDate(isoDate, { month: 'long', year: 'numeric' })

export const time = (isoDate) => formatDate(isoDate, { hour: 'numeric', minute: '2-digit' })

export function duration(minutes) {
    const hours = Math.floor(minutes / 60)
    const rest = minutes % 60
    return [hours && `${hours} hr`, rest && `${rest} min`].filter(Boolean).join(' ')
}