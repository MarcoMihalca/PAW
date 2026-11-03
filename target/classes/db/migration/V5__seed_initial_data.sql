-- ============================================================
-- V5: Popularea initiala a bazei de date (Seed Data)
-- ============================================================

-- 1. Utilizatori (1 Admin si 2 Ciclisti)
INSERT INTO users (username, email, password_hash, first_name, last_name, role)
VALUES
    ('admin_marco', 'marco.admin@veloapp.ro', '$2a$10$dummyHashForAdminAccount12345678901234567890', 'Marco', 'Popescu', 'ADMIN'),
    ('alex_rider',  'alex.ionescu@veloapp.ro', '$2a$10$dummyHashForUserAccount123456789012345678901', 'Alexandru', 'Ionescu', 'USER'),
    ('elena_mtb',   'elena.radulescu@veloapp.ro', '$2a$10$dummyHashForUserAccount223456789012345678902', 'Elena', 'Radulescu', 'USER');

-- 2. Functionalitati de prezentare ale aplicatiei mobile de ciclism
INSERT INTO app_features (title, category, description, icon_name, app_version, is_highlighted, display_order)
VALUES
    (
        'Tracking GPS de Inalta Precizie & Harta Offline',
        'NAVIGATION',
        'Inregistreaza fiecare tura cu bicicleta chiar si in zonele montane fara semnal. Descarca regiuni intregi direct pe telefon si primeste alerte vocale la fiecare intersectie.',
        'map-pin',
        'v2.1.0',
        TRUE,
        1
    ),
    (
        'Telemetrie Live: Cadenta, Putere (W) si Ritm Cardiac',
        'TELEMETRY',
        'Conecteaza senzori Bluetooth BLE / ANT+ direct in aplicatia mobila. Analizeaza zonele de efort, viteza medie si profilul de altitudine al traseului in timp real.',
        'activity',
        'v2.1.0',
        TRUE,
        2
    ),
    (
        'Provocari Comunitare & Group Rides Sincronizate',
        'COMMUNITY',
        'Participa la provocari saptamanale de kilometri alaturi de comunitatea din Romania. Clasamentele si progresul total se actualizeaza instantaneu pe web si pe mobil.',
        'users',
        'v2.0.0',
        TRUE,
        3
    ),
    (
        'Detectare Automata Accident & Partajare Locatie Live',
        'SAFETY',
        'Senzorii accelerometrului din telefon detecteaza opririle bruste sau caderile si trimit automat coordonatele GPS contactelor de urgenta daca nu confirmi ca esti in siguranta.',
        'shield-check',
        'v1.8.0',
        FALSE,
        4
    );

-- 3. Provocari / Trasee de ciclism (cu timer de expirare in viitor)
INSERT INTO cycling_challenges (
    title, description, location, difficulty,
    route_distance_km, elevation_gain_m, target_total_km,
    current_total_km, participants_count, expires_at, status, created_by
)
VALUES
    (
        'King of the Mountain: Ascensiunea Transfagarasan',
        'Provocarea comunitatii pentru cea mai spectaculoasa sosea alpina din Romania. Inregistreaza turele tale in aplicatia mobila si contribuie la obiectivul comun de 2.500 km catarati inainte de expirarea timpului!',
        'Transfagarasan (DN7C)',
        'PRO',
        90.50,
        2150,
        2500.00,
        315.50,
        3,
        CURRENT_TIMESTAMP + INTERVAL '7 days',
        'ACTIVE',
        1
    ),
    (
        'Turul de Weekend: Sprint Bucuresti - Palatul Snagov',
        'Traseu rapid de sosea cu diferenta mica de nivel, ideal pentru antrenamentele de grup de duminica dimineata. Adauga kilometrii parcursi pana la inchiderea cronometrului!',
        'Bucuresti - Ilfov',
        'EASY',
        45.00,
        180,
        1000.00,
        135.00,
        2,
        CURRENT_TIMESTAMP + INTERVAL '3 days',
        'ACTIVE',
        1
    ),
    (
        'Maratonul Carpatilor: Brasov - Poiana Brasov Enduro',
        'Traseu mixt de sosea si forestier pentru iubitorii de MTB si Gravel. Urcare sustinuta prin padure si coborare tehnica monitorizata prin GPS-ul aplicatiei.',
        'Brasov',
        'HARD',
        38.20,
        1120,
        1500.00,
        76.40,
        1,
        CURRENT_TIMESTAMP + INTERVAL '5 days',
        'ACTIVE',
        1
    ),
    (
        'Circuitul Dunarii: Cazanele Mari & Orsova',
        'Traseu pitoresc de anduranta de-a lungul defileului Dunarii, cu asfalt excelent si panorame spectaculoase.',
        'Mehedinti - Orsova',
        'MEDIUM',
        64.00,
        540,
        1200.00,
        0.00,
        0,
        CURRENT_TIMESTAMP + INTERVAL '10 days',
        'ACTIVE',
        1
    );

-- 4. Contributii / Ture inregistrate de utilizatori la provocarile active
INSERT INTO challenge_entries (challenge_id, user_id, logged_km, avg_speed_kmh, comment)
VALUES
    (1, 2, 125.00, 26.40, 'Urcare dinspre Cartisoara, vreme perfecta pentru sosea!'),
    (1, 3,  90.50, 23.10, 'Traseu complet sincronizat din aplicatia mobila.'),
    (1, 2, 100.00, 27.80, 'A doua tura din saptamana pe Transfagarasan.'),
    (2, 2,  90.00, 34.50, 'Tura dus-intors in pluton, vant din spate la intoarcere.'),
    (2, 3,  45.00, 30.20, 'Prima testare a telemetriei Bluetooth pe traseul de Snagov.'),
    (3, 3,  76.40, 19.80, 'Doua urcari spre Poiana pe traseul de MTB.');
