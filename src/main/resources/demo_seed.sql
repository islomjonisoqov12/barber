-- Demo data, loaded only with the demo profile (separator: @@). Comments must not contain quote characters.
-- Every block skips rows that already exist, so the script is safe on every start.
-- Fake telegram ids: barbers 910001+ (Tashkent) and 950001+ (Urgench), clients 910101+ and 960001+.

DO $$
BEGIN
    INSERT INTO users (id, created_date, updated_date, deleted, first_name, last_name, gender, phone,
                       phone_verified, role, smart_reminders, telegram_id)
    SELECT nextval('users_seq'), now(), now(), false, c.fname, c.lname, c.gender, c.phone, true, 'CLIENT', true, c.tg
    FROM (VALUES
        (910101, 'Jasur',    'Toshmatov',  'MALE',   '+998901234501'),
        (910102, 'Aziz',     'Karimov',    'MALE',   '+998901234502'),
        (910103, 'Bobur',    'Nazarov',    'MALE',   '+998901234503'),
        (910104, 'Kamola',   'Yusupova',   'FEMALE', '+998901234504'),
        (910105, 'Sevara',   'Aliyeva',    'FEMALE', '+998901234505'),
        (910106, 'Doniyor',  'Rashidov',   'MALE',   '+998901234506'),
        (910107, 'Shahzoda', 'Ergasheva',  'FEMALE', '+998901234507'),
        (910108, 'Temur',    'Xolmatov',   'MALE',   '+998901234508'),
        (960001, 'Bekzod',   'Rahimov',    'MALE',   '+998914521837'),
        (960002, 'Sardor',   'Yusupov',    'MALE',   '+998913307462'),
        (960003, 'Jasur',    'Matyoqubov', 'MALE',   '+998622264519'),
        (960004, 'Dilshod',  'Otajonov',   'MALE',   '+998914870253'),
        (960005, 'Madina',   'Sobirova',   'FEMALE', '+998913649128'),
        (960006, 'Gulnoza',  'Karimova',   'FEMALE', '+998915583046'),
        (960007, 'Shohruh',  'Bekchanov',  'MALE',   '+998917702391'),
        (960008, 'Nilufar',  'Rozmetova',  'FEMALE', '+998914136670')
    ) AS c(tg, fname, lname, gender, phone)
    WHERE NOT EXISTS (SELECT 1 FROM users u WHERE u.telegram_id = c.tg);
END $$
@@

DO $$
DECLARE
    b record;
    v_user_id bigint;
    v_profile_id bigint;
    v_clients bigint[];
    v_svc text[];
    v_dow int;
    v_i int;
    v_review_texts text[] := ARRAY[
        'Juda zo''r usta, soch aynan men xohlagandek chiqdi!',
        'Tez va sifatli. Navbat ham uzoq emas edi.',
        'Narxi hamyonbop, xizmat a''lo. Yana kelaman.',
        'Usta gaplashishga ham, ishiga ham usta :)',
        'Yaxshi, lekin biroz kutishga to''g''ri keldi.',
        'Toza, shinam joy. Tavsiya qilaman.',
        'Soqolni juda chiroyli shakllantirib berdi.',
        'O''rtacha. Keyingi safar boshqa ustaga yozilib ko''raman.',
        'Uyga kelib xizmat qildi, juda qulay bo''ldi.',
        'Har doim vaqtida qabul qiladi, rahmat!'];
BEGIN
    FOR b IN SELECT * FROM (VALUES
        -- Tashkent: 8 barbershops and 6 salons
        (910001, 'Akmal',     'Usmonov',     'MALE',   'Akmal Barber',             'BARBERSHOP', 'Chilonzor, Bunyodkor ko''chasi 12',      41.2762, 69.2041, 9,  'Klassik va zamonaviy soch turmaklari, issiq sochiq bilan soqol.', true,  40, 'TAS'),
        (910002, 'Farrux',    'Qodirov',     'MALE',   'Fade House',               'BARBERSHOP', 'Yunusobod, Amir Temur ko''chasi 107',    41.3641, 69.2869, 6,  'Fade va teksturali soch turmaklari ustasi.', false, 35, 'TAS'),
        (910003, 'Sanjar',    'Mirzayev',    'MALE',   'Gentlemen Club',           'BARBERSHOP', 'Mirzo Ulug''bek, Buyuk Ipak yo''li 15',  41.3262, 69.3375, 12, 'Premium barbershop. Qahva bepul.', false, 45, 'TAS'),
        (910004, 'Rustam',    'Saidov',      'MALE',   'Sergeli Barber',           'BARBERSHOP', 'Sergeli, Yangi Sergeli ko''chasi 3',     41.2283, 69.2185, 15, 'Arzon va tez. Bolalar uchun chegirma.', true,  30, 'TAS'),
        (910005, 'Otabek',    'Ismoilov',    'MALE',   'Old Town Barbers',         'BARBERSHOP', 'Shayxontohur, Chorsu bozori yonida',     41.3266, 69.2358, 20, 'Eski shahar ruhidagi sartaroshxona.', false, 30, 'TAS'),
        (910006, 'Sherzod',   'Abdullayev',  'MALE',   'Barber Bros',              'BARBERSHOP', 'Olmazor, Beruniy metro yonida',          41.3449, 69.2062, 5,  'Yosh jamoa, zamonaviy uslub.', true,  35, 'TAS'),
        (910007, 'Javohir',   'Tursunov',    'MALE',   'Novza Barber',             'BARBERSHOP', 'Chilonzor, Novza metro yonida',          41.2927, 69.2244, 7,  'Navbatsiz yozilish, qulay narxlar.', false, 30, 'TAS'),
        (910008, 'Ulugbek',   'Hamidov',     'MALE',   'Minor Barbershop',         'BARBERSHOP', 'Yunusobod, Minor metro yonida',          41.3380, 69.2858, 10, 'Soqol dizayni va soch bo''yash.', true,  40, 'TAS'),
        (910009, 'Dilnoza',   'Karimova',    'FEMALE', 'Dilnoza Beauty',           'SALON',      'Mirobod, Oybek metro yonida',            41.2963, 69.2793, 8,  'Soch bo''yash, ukladka, manikyur.', true,  60, 'TAS'),
        (910010, 'Malika',    'Rahimova',    'FEMALE', 'Malika Style',             'SALON',      'Yakkasaroy, Shota Rustaveli ko''chasi 22', 41.2870, 69.2645, 11, 'To''y va kechki turmaklar.', false, 60, 'TAS'),
        (910011, 'Nigora',    'Ahmedova',    'FEMALE', 'Nafis go''zallik saloni',  'SALON',      'Yunusobod, 4-mavze',                     41.3655, 69.2902, 6,  'Ayollar va bolalar uchun oilaviy salon.', false, 50, 'TAS'),
        (910012, 'Zarina',    'Tosheva',     'FEMALE', 'Zarina Studio',            'SALON',      'Mirzo Ulug''bek, Hamid Olimjon metro yonida', 41.3174, 69.3108, 9, 'Koloristika va kiprik uzaytirish.', false, 60, 'TAS'),
        (910013, 'Gulchehra', 'Nurmatova',   'FEMALE', 'Lola salon',               'SALON',      'Chilonzor, 9-kvartal',                   41.2790, 69.1985, 14, 'Tajribali ustalar, qulay narxlar.', false, 50, 'TAS'),
        (910014, 'Shahnoza',  'Qosimova',    'FEMALE', 'Shahnoza Beauty Lounge',   'SALON',      'Sergeli, Qo''yliq bozori yonida',         41.2408, 69.3310, 4,  'Manikyur, pedikyur va soch parvarishi.', false, 60, 'TAS'),
        -- Urgench: around Al-Khwarizmi University
        (950001, 'Javlonbek', 'Saidov',      'MALE',   'Javlon Barber',            'BARBERSHOP', 'Abdug''ozi Bahodirxon ko''chasi 165',    41.5562, 60.6288, 6,  'Klassik va zamonaviy soch turmaklari. Talabalarga 10% chegirma.', false, 35, 'URG'),
        (950002, 'Sardorbek', 'Allayorov',   'MALE',   'Xiva Barbershop',          'BARBERSHOP', 'Al-Xorazmiy ko''chasi 31',               41.5630, 60.6305, 8,  'Fade, soqol dizayni, issiq sochiq bilan soqol olish.', false, 40, 'URG'),
        (950003, 'Ulugbek',   'Masharipov',  'MALE',   'Gentleman Urganch',        'BARBERSHOP', 'Al-Xorazmiy ko''chasi 58',               41.5689, 60.6378, 10, 'Erkaklar uchun premium barbershop. Qahva bepul.', false, 45, 'URG'),
        (950004, 'Otabek',    'Xudoyberganov','MALE',  'Ustoz Otabek',             'BARBERSHOP', 'Pahlavon Mahmud ko''chasi 22',           41.5611, 60.6153, 15, '15 yillik tajriba. Bolalar va kattalar uchun.', true,  30, 'URG'),
        (950005, 'Malika',    'Jumaniyozova','FEMALE', 'Malika go''zallik saloni', 'SALON',      'Gurlan ko''chasi 45',                    41.5658, 60.6081, 7,  'Soch bo''yash, ukladka, manikyur.', true,  60, 'URG'),
        (950006, 'Dilnoza',   'Polvonova',   'FEMALE', 'Dilnoza Beauty Urganch',   'SALON',      'Ma''rifatchilar ko''chasi 9',            41.5528, 60.6048, 5,  'Koloristika, kiprik uzaytirish, to''y turmaklari.', false, 60, 'URG'),
        (950007, 'Azizbek',   'Ollaberganov','MALE',   'Old School Barber',        'BARBERSHOP', 'Gurlan ko''chasi 12',                    41.5697, 60.6134, 4,  'Retro uslubdagi sartaroshxona.', false, 35, 'URG'),
        (950008, 'Nodira',    'Sapayeva',    'FEMALE', 'Nafosat saloni',           'SALON',      'Baynalminalchilar ko''chasi 15',         41.5678, 60.6118, 12, 'Oilaviy salon: ayollar va bolalar uchun.', false, 50, 'URG'),
        (950009, 'Sherzod',   'Qurbonov',    'MALE',   'Sherzod Barber',           'BARBERSHOP', 'Al-Xorazmiy ko''chasi 112',              41.5486, 60.6315, 9,  'Uyga chiqib xizmat ko''rsataman (Urganch bo''ylab).', true,  40, 'URG'),
        (950010, 'Bekzod',    'Yoqubov',     'MALE',   'Bek Barbershop',           'BARBERSHOP', 'Abdug''ozi Bahodirxon ko''chasi 210',    41.5590, 60.6400, 3,  'Yosh jamoa, zamonaviy fade.', false, 30, 'URG'),
        (950011, 'Rustam',    'Ismoilov',    'MALE',   'Navro''z sartaroshxonasi', 'BARBERSHOP', 'Abdug''ozi Bahodirxon ko''chasi 180',    41.5595, 60.6258, 20, 'Mahalla sartaroshxonasi. Arzon va tez.', false, 25, 'URG')
    ) AS t(tg, fname, lname, gender, display_name, btype, address, lat, lng, exp, bio, home, avg_min, city)
    LOOP
        CONTINUE WHEN EXISTS (SELECT 1 FROM users WHERE telegram_id = b.tg);

        SELECT array_agg(id ORDER BY telegram_id) INTO v_clients
        FROM users
        WHERE telegram_id BETWEEN (CASE b.city WHEN 'TAS' THEN 910101 ELSE 960001 END)
                              AND (CASE b.city WHEN 'TAS' THEN 910108 ELSE 960008 END);

        INSERT INTO users (id, created_date, updated_date, deleted, first_name, last_name, gender, phone,
                           phone_verified, role, smart_reminders, telegram_id)
        VALUES (nextval('users_seq'), now(), now(), false, b.fname, b.lname, b.gender,
                '+99890' || lpad((b.tg % 100000 + 7100000)::text, 7, '0'), true, 'BARBER', true, b.tg)
        RETURNING id INTO v_user_id;

        INSERT INTO barber_profiles (id, created_by, created_date, updated_by, updated_date, address, avg_service_minutes,
                                     bio, camera_enabled, deleted, deposit_percent, display_name, experience_years,
                                     group_booking_enabled, home_service_enabled, home_service_extra_price,
                                     home_service_radius_km, lat, lng, rating_count, type, is_working_now, user_id)
        VALUES (nextval('barber_profiles_seq'), v_user_id, now(), v_user_id, now(), b.address, b.avg_min,
                b.bio, false, false, 50, b.display_name, b.exp,
                b.btype = 'SALON', b.home, CASE WHEN b.home THEN 30000 END,
                CASE WHEN b.home THEN 7 END, b.lat, b.lng, 0, b.btype, b.tg % 4 <> 0, v_user_id)
        RETURNING id INTO v_profile_id;

        FOREACH v_svc SLICE 1 IN ARRAY CASE WHEN b.btype = 'SALON' THEN ARRAY[
                ARRAY['Ayollar soch kesish', '60', '90000'],
                ARRAY['Soch bo''yash', '120', '300000'],
                ARRAY['Ukladka', '45', '80000'],
                ARRAY['Manikyur', '60', '70000'],
                ARRAY['Kiprik uzaytirish', '90', '150000']]
            ELSE ARRAY[
                ARRAY['Soch olish', '40', '50000'],
                ARRAY['Soqol olish', '20', '30000'],
                ARRAY['Soch + soqol', '60', '75000'],
                ARRAY['Fade', '45', '65000'],
                ARRAY['Bolalar soch olish', '25', '35000']] END
        LOOP
            -- 3 to 5 services per barber, prices differ by up to 20 percent
            CONTINUE WHEN v_svc[1] IN ('Bolalar soch olish', 'Kiprik uzaytirish') AND b.tg % 2 = 0;
            CONTINUE WHEN v_svc[1] IN ('Fade', 'Manikyur') AND b.tg % 3 = 0;
            INSERT INTO barber_services (id, created_by, created_date, updated_by, updated_date, is_active, deleted,
                                         duration_minutes, name, price, barber_id)
            VALUES (nextval('barber_services_seq'), v_user_id, now(), v_user_id, now(), true, false,
                    v_svc[2]::int, v_svc[1],
                    round(v_svc[3]::bigint * (0.8 + (b.tg % 5) * 0.1) / 5000) * 5000, v_profile_id);
        END LOOP;

        FOR v_dow IN 1..7 LOOP
            INSERT INTO working_hours (id, created_by, created_date, updated_by, updated_date, break_from, break_to,
                                       close_time, day_of_week, is_open, open_time, barber_id)
            VALUES (nextval('working_hours_seq'), v_user_id, now(), v_user_id, now(), time '13:00', time '14:00',
                    CASE WHEN v_dow = 7 THEN time '18:00' ELSE time '21:00' END, v_dow,
                    NOT (v_dow = 7 AND b.tg % 3 = 0),
                    CASE WHEN v_dow = 7 THEN time '10:00' ELSE time '09:00' END, v_profile_id);
        END LOOP;

        FOR v_i IN 1..(CASE b.city WHEN 'TAS' THEN 5 + b.tg % 11 ELSE 3 + b.tg % 5 END) LOOP
            INSERT INTO reviews (id, created_by, created_date, updated_by, updated_date, deleted, rating, text,
                                 author_id, barber_id)
            VALUES (nextval('reviews_seq'), v_clients[1 + (b.tg + v_i) % 8],
                    now() - ((v_i * 5 + b.tg % 7) || ' days')::interval,
                    v_clients[1 + (b.tg + v_i) % 8], now(), false,
                    CASE WHEN (b.tg + v_i) % 10 IN (4, 7) THEN 3 WHEN (b.tg + v_i) % 9 = 0 THEN 2
                         WHEN (b.tg + v_i) % 3 = 0 THEN 4 ELSE 5 END,
                    v_review_texts[1 + (b.tg + v_i) % 10],
                    v_clients[1 + (b.tg + v_i) % 8], v_profile_id);
        END LOOP;

        UPDATE barber_profiles bp
           SET rating_avg = r.avg_rating, rating_count = r.cnt
          FROM (SELECT round(avg(rating), 1) AS avg_rating, count(*) AS cnt
                  FROM reviews WHERE barber_id = v_profile_id AND reply_id IS NULL) r
         WHERE bp.id = v_profile_id;

        -- 0 to 5 people in the live queue, the first one already in the chair
        FOR v_i IN 1..(CASE WHEN b.tg % 4 = 0 THEN 0 ELSE b.tg % 6 END) LOOP
            INSERT INTO queue_entries (id, created_date, position, source, status, barber_id, client_id, started_at)
            VALUES (nextval('queue_entries_seq'), now() - ((60 - v_i * 10) || ' minutes')::interval, v_i,
                    CASE WHEN v_i % 2 = 0 THEN 'WALKIN' ELSE 'APP' END,
                    CASE WHEN v_i = 1 THEN 'IN_SERVICE' ELSE 'WAITING' END,
                    v_profile_id,
                    CASE WHEN v_i % 2 = 0 THEN NULL ELSE v_clients[1 + (b.tg + v_i * 3) % 8] END,
                    CASE WHEN v_i = 1 THEN now() - interval '15 minutes' END);
        END LOOP;
    END LOOP;
END $$
@@

-- Smart rebooking demo: Jasur had 5 haircuts at Akmal Barber, every 21 days on Saturday around 11:00
DO $$
DECLARE
    v_client_id bigint;
    v_barber_id bigint;
    v_service record;
    -- the next haircut (last one plus 21 days) falls on the coming Saturday
    v_last_saturday date := current_date + ((5 - extract(isodow FROM current_date)::int) % 7 + 7) % 7 + 1 - 21;
    v_start timestamptz;
    v_k int;
BEGIN
    SELECT id INTO v_client_id FROM users WHERE telegram_id = 910101;
    SELECT bp.id INTO v_barber_id FROM barber_profiles bp JOIN users u ON u.id = bp.user_id WHERE u.telegram_id = 910001;
    IF v_client_id IS NULL OR v_barber_id IS NULL
       OR EXISTS (SELECT 1 FROM bookings WHERE client_id = v_client_id AND status = 'DONE') THEN
        RETURN;
    END IF;
    SELECT id, price, duration_minutes INTO v_service
    FROM barber_services WHERE barber_id = v_barber_id AND name = 'Soch olish';

    FOR v_k IN 0..4 LOOP
        v_start := ((v_last_saturday - v_k * 21) + time '11:00' + ((v_k % 3 - 1) * 10 || ' minutes')::interval)
                   AT TIME ZONE 'Asia/Tashkent';
        INSERT INTO bookings (id, created_by, created_date, updated_by, updated_date, checkin_code, deleted,
                              deposit_amount, done_at, end_time, start_time, status, total_price, type,
                              barber_id, client_id, service_id)
        VALUES (nextval('bookings_seq'), v_client_id, v_start - interval '2 days', v_client_id, v_start, md5(random()::text),
                false, v_service.price / 2, v_start + make_interval(mins => v_service.duration_minutes),
                v_start + make_interval(mins => v_service.duration_minutes), v_start, 'DONE', v_service.price, 'IN_SHOP',
                v_barber_id, v_client_id, v_service.id);
    END LOOP;
END $$
@@

-- The admin account, its telegram id comes from ADMIN_TELEGRAM_ID (see application-demo.yml)
DO $$
DECLARE
    v_telegram_id text := current_setting('app.admin_telegram_id', true);
BEGIN
    IF v_telegram_id IS NULL OR v_telegram_id !~ '^[0-9]+$' THEN
        RETURN;
    END IF;
    INSERT INTO users (id, created_date, updated_date, deleted, first_name, phone_verified, role,
                       smart_reminders, telegram_id)
    VALUES (nextval('users_seq'), now(), now(), false, 'Admin', true, 'ADMIN', false, v_telegram_id::bigint)
    ON CONFLICT (telegram_id) DO UPDATE SET role = 'ADMIN', phone_verified = true
    WHERE users.role IS DISTINCT FROM 'BARBER';
END $$
@@

-- Holidays of this and next year (Eid dates move every year, the admin keeps them up to date)
DO $$
DECLARE
    v_year int := extract(year FROM current_date)::int;
    v_holiday record;
BEGIN
    FOR v_holiday IN
        SELECT * FROM (VALUES
            ('Yangi yil', make_date(v_year, 1, 1)),
            ('Yangi yil', make_date(v_year + 1, 1, 1)),
            ('Navro''z', make_date(v_year, 3, 21)),
            ('Navro''z', make_date(v_year + 1, 3, 21)),
            ('Ramazon hayiti', date '2026-03-20'),
            ('Ramazon hayiti', date '2027-03-10'),
            ('Qurbon hayiti', date '2026-05-27'),
            ('Qurbon hayiti', date '2027-05-16')
        ) AS h(name, day)
    LOOP
        INSERT INTO holidays (id, created_date, updated_date, deleted, name, date)
        SELECT nextval('holidays_seq'), now(), now(), false, v_holiday.name, v_holiday.day
        WHERE NOT EXISTS (SELECT 1 FROM holidays WHERE name = v_holiday.name AND date = v_holiday.day);
    END LOOP;
END $$
@@

-- Akmal Barber last year before New Year: 3 visits a day in the last week, 1 a day in the 8 weeks before,
-- so the stats page can compare the holiday rush with an ordinary week
DO $$
DECLARE
    v_holiday date := make_date(extract(year FROM current_date)::int, 1, 1);
    v_barber_id bigint;
    v_service record;
    v_client_ids bigint[];
    v_day date;
    v_per_day int;
    v_k int;
    v_n int := 0;
    v_start timestamptz;
BEGIN
    SELECT bp.id INTO v_barber_id
    FROM barber_profiles bp JOIN users u ON u.id = bp.user_id
    WHERE u.telegram_id = 910001;
    IF v_barber_id IS NULL OR EXISTS (
        SELECT 1 FROM bookings
        WHERE barber_id = v_barber_id AND start_time < v_holiday AND start_time >= v_holiday - 70) THEN
        RETURN;
    END IF;
    SELECT * INTO v_service FROM barber_services WHERE barber_id = v_barber_id ORDER BY id LIMIT 1;
    SELECT array_agg(id ORDER BY telegram_id) INTO v_client_ids
    FROM users WHERE telegram_id BETWEEN 910101 AND 910108;

    FOR v_day IN SELECT generate_series(v_holiday - 63, v_holiday - 1, interval '1 day')::date LOOP
        v_per_day := CASE WHEN v_day >= v_holiday - 7 THEN 3 ELSE 1 END;
        FOR v_k IN 1..v_per_day LOOP
            v_n := v_n + 1;
            v_start := (v_day + time '10:00' + make_interval(hours => v_k * 2)) AT TIME ZONE 'Asia/Tashkent';
            INSERT INTO bookings (id, created_by, created_date, updated_by, updated_date, checkin_code, deleted,
                                  deposit_amount, done_at, end_time, start_time, status, total_price, type,
                                  barber_id, client_id, service_id)
            VALUES (nextval('bookings_seq'), v_client_ids[1 + v_n % 8], v_start - interval '1 day',
                    v_client_ids[1 + v_n % 8], v_start, md5(random()::text), false, v_service.price / 2,
                    v_start + make_interval(mins => v_service.duration_minutes),
                    v_start + make_interval(mins => v_service.duration_minutes), v_start, 'DONE', v_service.price,
                    'IN_SHOP', v_barber_id, v_client_ids[1 + v_n % 8], v_service.id);
        END LOOP;
    END LOOP;
END $$
@@
