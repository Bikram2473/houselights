ALTER TABLE bookings ADD COLUMN cancelled_at TIMESTAMPTZ;

-- A cancelled booking gives its seat back, so it needs its own copy of the seat names.
ALTER TABLE bookings ADD COLUMN seat_labels VARCHAR(100);

UPDATE bookings b
SET seat_labels = (
    SELECT string_agg(s.row_label || s.seat_number, ', ' ORDER BY s.row_label, s.seat_number)
    FROM booked_seats bs
    JOIN seats s ON s.id = bs.seat_id
    WHERE bs.booking_id = b.id
);

ALTER TABLE bookings ALTER COLUMN seat_labels SET NOT NULL;