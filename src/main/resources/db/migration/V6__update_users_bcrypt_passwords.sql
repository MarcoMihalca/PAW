-- ============================================================
-- V6: Actualizarea hash-urilor BCrypt reale pentru conturile
--     initiale (pentru compatibilitate cu DelegatingPasswordEncoder)
--     - parola pentru admin_marco (ADMIN):  admin1234
--     - parola pentru alex_rider (USER):    client1234
--     - parola pentru elena_mtb (USER):     client1234
-- ============================================================

UPDATE users
SET password_hash = '{bcrypt}$2a$10$kI0keYqMoei6MWR6Fxk8uurWc0aHFp6MVaeXlMKw8SE5bG/JF199O'
WHERE username = 'admin_marco';

UPDATE users
SET password_hash = '{bcrypt}$2a$10$H9awdA2YaR7JrA2tSJYpGOdFnxDcQC0GRoMLH3oNhqCgKYUiXOpNm'
WHERE username IN ('alex_rider', 'elena_mtb');
