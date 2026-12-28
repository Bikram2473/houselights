INSERT INTO events (id, name, venue, starts_at) VALUES
    ('00000000-0000-0000-0000-0000000000e1', 'Monsoon Strings Live', 'Riverside Hall, Kolkata',   date_trunc('day', now()) + INTERVAL '30 days 13 hours 30 minutes'),
    ('00000000-0000-0000-0000-0000000000e2', 'The Late Laugh Show',  'Lantern Theatre, Bengaluru', date_trunc('day', now()) + INTERVAL '45 days 14 hours 30 minutes'),
    ('00000000-0000-0000-0000-0000000000e3', 'Midnight Robots',      'Orbit Cinema, Bhubaneswar',  date_trunc('day', now()) + INTERVAL '60 days 15 hours 30 minutes');

-- 8 rows (A to H) of 12 seats for every event. Front rows cost more.
INSERT INTO seats (id, event_id, row_label, seat_number, price_paise)
SELECT gen_random_uuid(),
       e.id,
       chr(64+r),
       n,
       CASE WHEN r <= 2 THEN 150000 WHEN r <= 5 THEN 90000 ELSE 50000 END
FROM events e
CROSS JOIN generate_series(1, 8) AS r
CROSS JOIN generate_series(1, 12) as n;