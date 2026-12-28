CREATE TABLE users (
    id              UUID PRIMARY KEY,
    name            VARCHAR(100) NOT NULL,
    email           VARCHAR(100) NOT NULL UNIQUE CHECK (email = lower(email)),
    password_hash   VARCHAR(100) NOT NULL,
    created_at      TIMESTAMPTZ   NOT NULL DEFAULT now()
);

CREATE TABLE events (
    id              UUID PRIMARY KEY,
    name            VARCHAR(150) NOT NULL,
    venue           VARCHAR(150) NOT NULL,
    starts_at       TIMESTAMPTZ   NOT NULL
);

CREATE TABLE seats (
    id              UUID PRIMARY KEY,
    event_id        UUID        NOT NULL REFERENCES events (id),
    row_label       VARCHAR(2)  NOT NULL,
    seat_number     INT         NOT NULL CHECK (seat_number > 0),
    price_paise     BIGINT      NOT NULL CHECK (price_paise > 0),
    CONSTRAINT      one_seat_per_position UNIQUE (event_id, row_label, seat_number)
);

CREATE TABLE bookings (
    id              UUID PRIMARY KEY,
    user_id         UUID        NOT NULL REFERENCES users (id),
    event_id        UUID        NOT NULL REFERENCES events (id),
    hold_id         UUID        NOT NULL UNIQUE,
    total_paise     BIGINT      NOT NULL CHECK (total_paise > 0),
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE INDEX idx_bookings_user ON bookings (user_id, created_at DESC);

CREATE TABLE booked_seats (
    seat_id         UUID PRIMARY KEY REFERENCES seats (id),
    booking_id      UUID NOT NULL REFERENCES bookings (id)
);

CREATE INDEX idx_booked_seats_booking ON booked_seats (booking_id);