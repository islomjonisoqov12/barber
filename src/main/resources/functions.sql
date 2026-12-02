-- Loaded on every start by Spring SQL init (separator: @@). Comments must not contain quote characters.

CREATE OR REPLACE FUNCTION barber_day_off(p_barber_id bigint, p_from timestamp, p_to timestamp)
RETURNS boolean
LANGUAGE sql
STABLE
AS $$
    SELECT EXISTS (
        SELECT 1
        FROM announcements a
        WHERE a.barber_id = p_barber_id
          AND a.deleted = false
          AND a.type = 'DAY_OFF'
          AND a.off_from < p_to AT TIME ZONE 'Asia/Tashkent'
          AND a.off_to > p_from AT TIME ZONE 'Asia/Tashkent'
    )
$$
@@

-- Working hours of one day in Tashkent local time. Barbers without working hours yet are open every day
-- 09:00-20:00. Holiday mode (until holiday_mode_until) opens every day 08:00-23:00 without a break,
-- for the rush before a holiday. Announced day offs are checked separately with barber_day_off.
CREATE OR REPLACE FUNCTION barber_day(p_barber_id bigint, p_date date)
RETURNS TABLE (works boolean, opens_at timestamp, closes_at timestamp, break_from timestamp, break_to timestamp)
LANGUAGE sql
STABLE
AS $$
SELECT b.holiday OR COALESCE(wh.is_open, true),
       p_date + CASE WHEN b.holiday THEN time '08:00' ELSE COALESCE(wh.open_time, time '09:00') END,
       p_date + CASE WHEN b.holiday THEN time '23:00' ELSE COALESCE(wh.close_time, time '20:00') END,
       CASE WHEN b.holiday THEN NULL ELSE p_date + wh.break_from END,
       CASE WHEN b.holiday THEN NULL ELSE p_date + wh.break_to END
FROM (SELECT bp.id, COALESCE(bp.holiday_mode_until >= p_date, false) AS holiday
      FROM barber_profiles bp
      WHERE bp.id = p_barber_id) b
LEFT JOIN working_hours wh ON wh.barber_id = b.id AND wh.day_of_week = extract(isodow FROM p_date)
$$
@@

-- Great-circle (Haversine) distance in kilometres
CREATE OR REPLACE FUNCTION distance_km(p_lat1 double precision, p_lng1 double precision,
                                       p_lat2 double precision, p_lng2 double precision)
RETURNS double precision
LANGUAGE sql
IMMUTABLE
AS $$
    SELECT 6371 * 2 * asin(sqrt(
        power(sin(radians(p_lat2 - p_lat1) / 2), 2)
        + cos(radians(p_lat1)) * cos(radians(p_lat2)) * power(sin(radians(p_lng2 - p_lng1) / 2), 2)
    ))
$$
@@

-- OPEN, CLOSED (outside working hours or on a break) or DAY_OFF (not working today) in Tashkent time.
CREATE OR REPLACE FUNCTION barber_status_now(p_barber_id bigint)
RETURNS text
LANGUAGE sql
STABLE
AS $$
WITH clock AS (
    SELECT now() AT TIME ZONE 'Asia/Tashkent' AS local_now
)
SELECT CASE
           WHEN NOT d.works OR barber_day_off(p_barber_id, c.local_now, c.local_now) THEN 'DAY_OFF'
           WHEN c.local_now >= d.opens_at AND c.local_now < d.closes_at
                AND NOT COALESCE(c.local_now >= d.break_from AND c.local_now < d.break_to, false) THEN 'OPEN'
           ELSE 'CLOSED'
       END
FROM clock c
CROSS JOIN LATERAL barber_day(p_barber_id, c.local_now::date) d
$$
@@

-- Barbers the client follows, newest follow first, with status, queue and the last announcement of the week.
-- Distance is null when the client location is unknown.
CREATE OR REPLACE FUNCTION get_client_follows(p_client_id bigint, p_lat double precision, p_lng double precision)
RETURNS json
LANGUAGE sql
STABLE
AS $$
SELECT COALESCE(json_agg(json_build_object(
           'id', bp.id,
           'displayName', bp.display_name,
           'photoUrl', bp.photo_url,
           'ratingAvg', bp.rating_avg,
           'ratingCount', bp.rating_count,
           'distanceKm', CASE WHEN p_lat IS NULL OR p_lng IS NULL OR bp.lat IS NULL THEN NULL
                              ELSE round(distance_km(p_lat, p_lng, bp.lat, bp.lng)::numeric, 2) END,
           'status', barber_status_now(bp.id),
           'queueCount', (SELECT count(*) FROM queue_entries q
                          WHERE q.barber_id = bp.id AND q.status IN ('WAITING', 'IN_SERVICE')),
           'lastAnnouncement', (SELECT a.text FROM announcements a
                                WHERE a.barber_id = bp.id AND a.deleted = false
                                  AND a.created_date > now() - interval '7 days'
                                ORDER BY a.created_date DESC LIMIT 1),
           'notify', f.notify
       ) ORDER BY f.created_date DESC), '[]'::json)
FROM follows f
JOIN barber_profiles bp ON bp.id = f.barber_id AND bp.deleted = false
WHERE f.client_id = p_client_id
$$
@@

-- Every 30 minute start time of the day that fits p_minutes (default: avg_service_minutes).
CREATE OR REPLACE FUNCTION get_barber_slots(p_barber_id bigint, p_date date, p_minutes integer)
RETURNS json
LANGUAGE sql
STABLE
AS $$
WITH barber AS (
    SELECT bp.id,
           make_interval(mins => COALESCE(p_minutes, bp.avg_service_minutes)) AS service_length,
           d.works, d.opens_at, d.closes_at, d.break_from, d.break_to
    FROM barber_profiles bp
    CROSS JOIN LATERAL barber_day(bp.id, p_date) d
    WHERE bp.id = p_barber_id AND bp.deleted = false
),
slots AS (
    SELECT slot, b.id, b.service_length
    FROM barber b
    CROSS JOIN generate_series(b.opens_at, b.closes_at - b.service_length, interval '30 minutes') AS slot
    WHERE b.works
      AND slot > now() AT TIME ZONE 'Asia/Tashkent'
      AND NOT COALESCE(slot < b.break_to AND slot + b.service_length > b.break_from, false)
)
SELECT COALESCE(json_agg(json_build_object(
           'time', to_char(s.slot, 'HH24:MI'),
           'status', CASE
               WHEN barber_day_off(s.id, s.slot, s.slot + s.service_length) THEN 'DAY_OFF'
               WHEN EXISTS (
                   SELECT 1
                   FROM bookings b
                   WHERE b.barber_id = s.id
                     AND b.deleted = false
                     AND b.status IN ('PENDING_PAYMENT', 'CONFIRMED', 'CHECKED_IN')
                     AND b.start_time < (s.slot + s.service_length) AT TIME ZONE 'Asia/Tashkent'
                     AND b.end_time > s.slot AT TIME ZONE 'Asia/Tashkent') THEN 'BUSY'
               ELSE 'FREE'
           END
       ) ORDER BY s.slot), '[]'::json)
FROM slots s
$$
@@

CREATE OR REPLACE FUNCTION get_nearby_barbers(
    p_lat double precision,
    p_lng double precision,
    p_radius_km double precision,
    p_type varchar,
    p_home_service boolean,
    p_open_now boolean,
    p_min_rating numeric
)
RETURNS json
LANGUAGE sql
STABLE
AS $$
WITH clock AS (
    SELECT now() AT TIME ZONE 'Asia/Tashkent' AS local_now,
           (now() AT TIME ZONE 'Asia/Tashkent')::date AS today
),
candidates AS (
    SELECT bp.id, bp.display_name, bp.photo_url, bp.rating_avg, bp.rating_count, bp.lat, bp.lng,
           bp.address, bp.avg_service_minutes, bp.is_working_now, bp.home_service_enabled,
           bp.home_service_extra_price, bp.holiday_mode_until,
           distance_km(p_lat, p_lng, bp.lat, bp.lng) AS distance_km
    FROM barber_profiles bp
    WHERE bp.deleted = false
      AND bp.lat BETWEEN p_lat - p_radius_km / 111.0 AND p_lat + p_radius_km / 111.0
      AND bp.lng BETWEEN p_lng - p_radius_km / (111.0 * cos(radians(p_lat)))
                     AND p_lng + p_radius_km / (111.0 * cos(radians(p_lat)))
      AND (p_type IS NULL OR bp.type = p_type)
      AND (p_home_service IS NULL OR bp.home_service_enabled = p_home_service)
      AND (p_min_rating IS NULL OR bp.rating_avg >= p_min_rating)
),
schedule AS (
    SELECT c.*,
           clock.local_now,
           clock.today,
           d.works AS works_today, d.opens_at, d.closes_at, d.break_from, d.break_to
    FROM candidates c
    CROSS JOIN clock
    CROSS JOIN LATERAL barber_day(c.id, clock.today) d
    WHERE c.distance_km <= p_radius_km
),
evaluated AS (
    SELECT s.*,
           (SELECT count(*)
              FROM queue_entries q
             WHERE q.barber_id = s.id AND q.status IN ('WAITING', 'IN_SERVICE')) AS queue_count,
           s.works_today
               AND s.local_now >= s.opens_at AND s.local_now < s.closes_at
               AND NOT COALESCE(s.local_now >= s.break_from AND s.local_now < s.break_to, false)
               AND NOT barber_day_off(s.id, s.local_now, s.local_now) AS open_now
    FROM schedule s
),
nearest AS (
    SELECT e.*, free.slots
    FROM evaluated e
    LEFT JOIN LATERAL (
        SELECT json_agg(first_slots.value ->> 'time' ORDER BY first_slots.idx) AS slots
        FROM (
            SELECT slot.value, slot.idx
            FROM json_array_elements(get_barber_slots(e.id, e.today, NULL)) WITH ORDINALITY AS slot(value, idx)
            WHERE slot.value ->> 'status' = 'FREE'
            ORDER BY slot.idx
            LIMIT 3
        ) first_slots
    ) free ON true
    WHERE p_open_now IS NOT TRUE OR e.open_now
    ORDER BY e.distance_km
    LIMIT 100
)
SELECT COALESCE(json_agg(json_build_object(
           'id', n.id,
           'displayName', n.display_name,
           'photoUrl', n.photo_url,
           'ratingAvg', n.rating_avg,
           'ratingCount', n.rating_count,
           'lat', n.lat,
           'lng', n.lng,
           'address', n.address,
           'distanceKm', round(n.distance_km::numeric, 2),
           'queueCount', n.queue_count,
           'waitMinutes', n.queue_count * n.avg_service_minutes,
           'workingNow', n.is_working_now,
           'openNow', n.open_now,
           'homeServiceEnabled', n.home_service_enabled,
           'homeServiceExtraPrice', n.home_service_extra_price,
           'freeSlots', COALESCE(n.slots, '[]'::json),
           'nextFreeSlot', n.slots ->> 0
       ) ORDER BY n.distance_km), '[]'::json)
FROM nearest n
$$
@@

-- All replies below a review, at any depth
CREATE OR REPLACE FUNCTION review_thread_ids(p_root_id bigint)
RETURNS TABLE (id bigint)
LANGUAGE sql
STABLE
AS $$
    WITH RECURSIVE thread AS (
        SELECT r.id FROM reviews r WHERE r.reply_id = p_root_id AND r.deleted = false
        UNION ALL
        SELECT r.id FROM reviews r JOIN thread t ON r.reply_id = t.id WHERE r.deleted = false
    )
    SELECT thread.id FROM thread
$$
@@

CREATE OR REPLACE FUNCTION review_json(r reviews)
RETURNS json
LANGUAGE sql
STABLE
AS $$
    SELECT json_build_object(
        'id', r.id,
        'replyId', r.reply_id,
        'rating', r.rating,
        'text', r.text,
        'photoUrl', r.photo_url,
        'createdDate', r.created_date,
        'byBarber', u.role = 'BARBER',
        'author', json_build_object('id', u.id, 'firstName', u.first_name, 'username', u.username),
        'replyCount', (SELECT count(*) FROM review_thread_ids(r.id))
    )
    FROM users u
    WHERE u.id = r.author_id
$$
@@

CREATE OR REPLACE FUNCTION get_barber_reviews(p_barber_id bigint, p_limit integer, p_offset integer)
RETURNS json
LANGUAGE sql
STABLE
AS $$
    SELECT COALESCE(json_agg(review_json(r) ORDER BY r.created_date DESC), '[]'::json)
    FROM reviews r
    WHERE r.id IN (
        SELECT main.id
        FROM reviews main
        WHERE main.barber_id = p_barber_id AND main.reply_id IS NULL AND main.deleted = false
        ORDER BY main.created_date DESC
        LIMIT p_limit OFFSET p_offset
    )
$$
@@

CREATE OR REPLACE FUNCTION get_review_replies(p_root_id bigint)
RETURNS json
LANGUAGE sql
STABLE
AS $$
    SELECT COALESCE(json_agg(review_json(r) ORDER BY r.created_date), '[]'::json)
    FROM reviews r
    WHERE r.id IN (SELECT id FROM review_thread_ids(p_root_id))
$$
@@

-- Paid bookings, revenue, cancellations, busiest hours and follower growth of one barber for [p_from, p_to].
-- Revenue counts finished bookings plus deposits the barber kept (no-shows and late cancellations).
CREATE OR REPLACE FUNCTION get_barber_stats(p_barber_id bigint, p_from date, p_to date)
RETURNS json
LANGUAGE sql
STABLE
AS $$
WITH period AS (
    SELECT p_from::timestamp AT TIME ZONE 'Asia/Tashkent' AS from_ts,
           (p_to + 1)::timestamp AT TIME ZONE 'Asia/Tashkent' AS to_ts
),
paid AS (
    SELECT b.*, p.status AS payment_status
    FROM bookings b
    JOIN payments p ON p.booking_id = b.id AND p.deleted = false
    CROSS JOIN period
    WHERE b.barber_id = p_barber_id AND b.deleted = false
      AND b.start_time >= period.from_ts AND b.start_time < period.to_ts
),
visits AS (
    SELECT start_time AT TIME ZONE 'Asia/Tashkent' AS local_time
    FROM paid
    WHERE status IN ('CONFIRMED', 'CHECKED_IN', 'DONE')
    UNION ALL
    SELECT q.started_at AT TIME ZONE 'Asia/Tashkent'
    FROM queue_entries q
    CROSS JOIN period
    WHERE q.barber_id = p_barber_id AND q.source = 'WALKIN'
      AND q.started_at >= period.from_ts AND q.started_at < period.to_ts
),
hours AS (
    SELECT extract(hour FROM COALESCE(min(open_time), time '09:00'))::int AS first_hour,
           extract(hour FROM COALESCE(max(close_time), time '20:00'))::int - 1 AS last_hour
    FROM working_hours
    WHERE barber_id = p_barber_id AND is_open
),
hour_load AS (
    SELECT h.hour, count(v.local_time) AS visits
    FROM hours
    CROSS JOIN generate_series(hours.first_hour, hours.last_hour) AS h(hour)
    LEFT JOIN visits v ON extract(hour FROM v.local_time) = h.hour
    GROUP BY h.hour
),
days AS (
    SELECT d::date AS day FROM generate_series(p_from, p_to, interval '1 day') AS d
)
SELECT json_build_object(
    'bookings', (SELECT count(*) FROM paid),
    'revenue', (SELECT COALESCE(sum(CASE
                    WHEN status = 'DONE' THEN total_price
                    WHEN payment_status = 'PAID' AND status IN ('NO_SHOW', 'CANCELLED_BY_CLIENT') THEN deposit_amount
                    ELSE 0 END), 0) FROM paid),
    'cancelled', (SELECT count(*) FROM paid WHERE status IN ('CANCELLED_BY_CLIENT', 'CANCELLED_BY_BARBER')),
    'noShow', (SELECT count(*) FROM paid WHERE status = 'NO_SHOW'),
    'walkIns', (SELECT count(*) FROM visits) - (SELECT count(*) FROM paid WHERE status IN ('CONFIRMED', 'CHECKED_IN', 'DONE')),
    'ratingAvg', (SELECT rating_avg FROM barber_profiles WHERE id = p_barber_id),
    'ratingCount', (SELECT rating_count FROM barber_profiles WHERE id = p_barber_id),
    'followers', (SELECT count(*) FROM follows WHERE barber_id = p_barber_id),
    'daily', (SELECT json_agg(json_build_object(
                  'date', days.day,
                  'count', (SELECT count(*) FROM paid WHERE (paid.start_time AT TIME ZONE 'Asia/Tashkent')::date = days.day)
              ) ORDER BY days.day) FROM days),
    'followersDaily', (SELECT json_agg(json_build_object(
                  'date', days.day,
                  'count', (SELECT count(*) FROM follows f
                            WHERE f.barber_id = p_barber_id
                              AND (f.created_date AT TIME ZONE 'Asia/Tashkent')::date = days.day)
              ) ORDER BY days.day) FROM days),
    'heatmap', (SELECT COALESCE(json_agg(json_build_object('dayOfWeek', cell.dow, 'hour', cell.hour, 'count', cell.visits)), '[]'::json)
                FROM (SELECT extract(isodow FROM local_time)::int AS dow, extract(hour FROM local_time)::int AS hour,
                             count(*) AS visits
                      FROM visits GROUP BY 1, 2) cell),
    'quietHours', (SELECT COALESCE(json_agg(quiet.hour ORDER BY quiet.hour), '[]'::json)
                   FROM (SELECT hour FROM hour_load ORDER BY visits, hour LIMIT 3) quiet)
)
$$
@@

-- Totals for the admin page and paid bookings per day for [p_from, p_to].
CREATE OR REPLACE FUNCTION get_admin_stats(p_from date, p_to date)
RETURNS json
LANGUAGE sql
STABLE
AS $$
WITH paid AS (
    SELECT b.start_time
    FROM bookings b
    WHERE b.deleted = false
      AND EXISTS (SELECT 1 FROM payments p WHERE p.booking_id = b.id AND p.deleted = false)
)
SELECT json_build_object(
    'users', (SELECT count(*) FROM users WHERE deleted = false),
    'clients', (SELECT count(*) FROM users WHERE deleted = false AND role = 'CLIENT'),
    'barbers', (SELECT count(*) FROM barber_profiles WHERE deleted = false),
    'bookings', (SELECT count(*) FROM paid),
    'daily', (SELECT json_agg(json_build_object(
                  'date', d::date,
                  'count', (SELECT count(*) FROM paid WHERE (paid.start_time AT TIME ZONE 'Asia/Tashkent')::date = d::date)
              ) ORDER BY d) FROM generate_series(p_from, p_to, interval '1 day') AS d)
)
$$
@@

-- Booking habits of a client from DONE bookings (smart rebooking). Times are in Tashkent.
-- intervalDays is the median gap between consecutive visits, favoriteHour the median start hour,
-- favoriteServiceId the most frequent service at the favorite barber. Null when nothing is done yet.
CREATE OR REPLACE FUNCTION get_client_habits(p_client_id bigint)
RETURNS json
LANGUAGE sql
STABLE
AS $$
WITH done AS (
    SELECT b.barber_id,
           b.service_id,
           b.start_time AT TIME ZONE 'Asia/Tashkent' AS local_start
    FROM bookings b
    WHERE b.client_id = p_client_id AND b.status = 'DONE' AND b.deleted = false
),
gaps AS (
    SELECT local_start::date - lag(local_start::date) OVER (ORDER BY local_start) AS days
    FROM done
),
favorite_barber AS (
    SELECT barber_id FROM done GROUP BY barber_id ORDER BY count(*) DESC, max(local_start) DESC LIMIT 1
)
SELECT CASE WHEN count(*) = 0 THEN NULL ELSE json_build_object(
           'clientId', p_client_id,
           'doneCount', count(*),
           'lastDone', max(local_start)::date,
           'intervalDays', (SELECT round(percentile_cont(0.5) WITHIN GROUP (ORDER BY days))::int
                            FROM gaps WHERE days > 0),
           'favoriteBarberId', (SELECT barber_id FROM favorite_barber),
           'favoriteServiceId', (SELECT d.service_id FROM done d
                                 WHERE d.barber_id = (SELECT barber_id FROM favorite_barber)
                                 GROUP BY d.service_id ORDER BY count(*) DESC LIMIT 1),
           'favoriteWeekday', (SELECT extract(isodow FROM d.local_start)::int FROM done d
                               GROUP BY 1 ORDER BY count(*) DESC, 1 LIMIT 1),
           'favoriteMinute', (SELECT round(percentile_cont(0.5) WITHIN GROUP (
                                  ORDER BY extract(hour FROM d.local_start) * 60 + extract(minute FROM d.local_start)))::int
                              FROM done d)
       ) END
FROM done
$$
@@

-- Free slots (default service length) of a barber over a range of days, for the holiday warning.
CREATE OR REPLACE FUNCTION count_free_slots(p_barber_id bigint, p_from date, p_to date)
RETURNS integer
LANGUAGE sql
STABLE
AS $$
SELECT count(*)::int
FROM generate_series(p_from, p_to, interval '1 day') AS day
CROSS JOIN LATERAL json_array_elements(get_barber_slots(p_barber_id, day::date, NULL)) AS slot
WHERE slot ->> 'status' = 'FREE'
$$
@@

-- The next holiday and how busy the barber was in the 7 days before the same holiday last year,
-- next to an ordinary week (average of the 8 weeks before that). Null when no holiday is ahead.
CREATE OR REPLACE FUNCTION get_holiday_insight(p_barber_id bigint)
RETURNS json
LANGUAGE sql
STABLE
AS $$
WITH next_holiday AS (
    SELECT h.name, h.date
    FROM holidays h
    WHERE h.deleted = false AND h.date >= (now() AT TIME ZONE 'Asia/Tashkent')::date
    ORDER BY h.date
    LIMIT 1
),
last_year AS (
    SELECT h.date
    FROM holidays h
    JOIN next_holiday n ON h.name = n.name AND h.date < n.date - 300
    WHERE h.deleted = false
    ORDER BY h.date DESC
    LIMIT 1
),
visits AS (
    SELECT (b.start_time AT TIME ZONE 'Asia/Tashkent')::date AS day
    FROM bookings b
    WHERE b.barber_id = p_barber_id AND b.deleted = false
      AND b.status IN ('CONFIRMED', 'CHECKED_IN', 'DONE', 'NO_SHOW')
)
SELECT json_build_object(
           'holidayName', n.name,
           'holidayDate', n.date,
           'lastYearDate', l.date,
           'lastYearBookings', CASE WHEN l.date IS NULL THEN NULL ELSE
               (SELECT count(*) FROM visits v WHERE v.day BETWEEN l.date - 7 AND l.date - 1) END,
           'usualWeekBookings', CASE WHEN l.date IS NULL THEN NULL ELSE
               (SELECT round(count(*) / 8.0)::int FROM visits v WHERE v.day BETWEEN l.date - 63 AND l.date - 8) END)
FROM next_holiday n
LEFT JOIN last_year l ON true
$$
@@
