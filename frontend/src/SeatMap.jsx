import { Fragment } from 'react'
import { formatPaise } from './format.js'

const statusNames = { AVAILABLE: 'available', HELD: 'on hold', BOOKED: 'sold' }

export default function SeatMap({ seats, front, selectedIds, onToggle }) {
    const rows = [...new Set(seats.map((seat) => seat.row))]
    const prices = [...new Set(seats.map((seat) => seat.pricePaise))].sort((a, b) => b - a)

    return (
        <div className="hall">
            <div className="stage">{front}</div>

            <div className="seats">
                {rows.map((row) => (
                    <Fragment key={row}>
                        <span className="row-name">{row}</span>
                        {seats.filter((seat) => seat.row === row).map((seat) => {
                            const isSelected = selectedIds.includes(seat.id)
                            const classes = [
                                'seat',
                                `tier-${prices.indexOf(seat.pricePaise) + 1}`,
                                isSelected && 'selected',
                                seat.status === 'HELD' && !isSelected && 'held',
                                !isSelected && seat.change,
                            ]
                            return (
                                <button key={seat.id}
                                        className={classes.filter(Boolean).join(' ')}
                                        disabled={seat.status !== 'AVAILABLE'}
                                        aria-pressed={isSelected}
                                        aria-label={`Seat ${seat.row}${seat.number}, ${formatPaise(seat.pricePaise)}, ${statusNames[seat.status]}`}
                                        onClick={() => onToggle(seat)}>
                                    {seat.number}
                                </button>
                            )
                        })}
                    </Fragment>
                ))}
            </div>

            <ul className="legend">
                {prices.map((price, index) => (
                    <li key={price}><span className={`swatch tier-${index + 1}`} />{formatPaise(price)}</li>
                ))}
                <li><span className="swatch selected" />Your pick</li>
                <li><span className="swatch held" />On hold</li>
                <li><span className="swatch taken" />Sold</li>
            </ul>
        </div>
    )
}