ALTER TABLE events
    ADD COLUMN category         VARCHAR(20)  NOT NULL DEFAULT 'Music',
    ADD COLUMN city             VARCHAR(50)  NOT NULL DEFAULT '',
    ADD COLUMN duration_minutes INT          NOT NULL DEFAULT 120,
    ADD COLUMN description      VARCHAR(500) NOT NULL DEFAULT '';

UPDATE events SET category = 'Music', city = 'Kolkata', venue = 'Riverside Hall', duration_minutes = 150,
                  description = 'Six string players, one rain-soaked evening. Old monsoon ragas meet new arrangements for violin, sarod and guitar.'
WHERE id = '00000000-0000-0000-0000-0000000000e1';

UPDATE events SET category = 'Comedy', city = 'Bengaluru', venue = 'Lantern Theatre', duration_minutes = 90,
                  description = 'Four stand-up comics, one microphone and no early nights. Expect stories about traffic, landlords and group chats.'
WHERE id = '00000000-0000-0000-0000-0000000000e2';

UPDATE events SET category = 'Movies', city = 'Bhubaneswar', venue = 'Orbit Cinema', duration_minutes = 128,
                  description = 'When the city sleeps, its delivery robots start asking questions. A science-fiction adventure for the whole family.'
WHERE id = '00000000-0000-0000-0000-0000000000e3';

INSERT INTO events (id, name, venue, city, category, duration_minutes, starts_at, description) VALUES
    ('00000000-0000-0000-0000-0000000000e4', 'The Paper Kingdom', 'Banyan Playhouse', 'Kolkata', 'Theatre', 110,
    date_trunc('day', now()) + INTERVAL '21 days 13 hours',
     'A queen rules a country made of paper, and the rainy season is coming. A play with live music and hand-made sets.'),
    ('00000000-0000-0000-0000-0000000000e5', 'Basement Bassline', 'Warehouse Nine', 'Bengaluru', 'Music', 240,
    date_trunc('day', now()) + INTERVAL '35 days 15 hours 30 minutes',
    'Four hours of vinyl-only sets on a proper sound system. Come early, wear comfortable shoes.'),
    ('00000000-0000-0000-0000-0000000000e6', 'Uncle Logic', 'The Tin Shed', 'Mumbai', 'Comedy', 75,
    date_trunc('day', now()) + INTERVAL '26 days 14 hours 30 minutes',
    'A one-person show about the advice nobody asked for, and the uncles who gave it anyway.'),
    ('00000000-0000-0000-0000-0000000000e7', 'The Last Lighthouse', 'Harbour Screens', 'Mumbai', 'Movies', 116,
    date_trunc('day', now()) + INTERVAL '40 days 12 hours 30 minutes',
    'A keeper refuses to switch off the last working light on the coast. A quiet, beautiful drama.'),
    ('00000000-0000-0000-0000-0000000000e8', 'House of Masks', 'Mirror Court', 'Bhubaneswar', 'Theatre', 95,
    date_trunc('day', now()) + INTERVAL '52 days 13 hours 30 minutes',
    'Every guest arrives in a mask. One of them never takes it off. A mystery played around the audience.');

INSERT INTO seats (id, event_id, row_label, seat_number, price_paise)
SELECT gen_random_uuid(),
       e.id,
       chr(64 + r),
       n,
       CASE WHEN r <= 2 THEN 120000 WHEN r <= 5 THEN 70000 ELSE 40000 END
FROM events e
         CROSS JOIN generate_series(1, 8) AS r
         CROSS JOIN generate_series(1, 12) AS n
WHERE NOT EXISTS (SELECT 1 FROM seats s WHERE s.event_id = e.id);