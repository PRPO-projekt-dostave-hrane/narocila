--liquibase formatted sql

--changeset matic:4 context:dev,test
INSERT INTO narocilo (id, restavracija_id, status, naslov_dostave, ustvarjeno, transakcija_id) VALUES
    ('n-1', 'r-1', 'CAKA_NA_SPREJEM', 'Večna pot 113, Ljubljana', '2026-11-14T18:00:00Z', NULL),
    ('n-2', 'r-1', 'SPREJETO',        'Večna pot 113, Ljubljana', '2026-11-14T18:10:00Z', NULL),
    ('n-3', 'r-1', 'PLACANO',         'Večna pot 113, Ljubljana', '2026-11-14T18:20:00Z', 'tx-0003'),
    ('n-4', 'r-1', 'V_DOSTAVI',       'Večna pot 113, Ljubljana', '2026-11-14T18:30:00Z', 'tx-0004'),
    ('n-5', 'r-1', 'DOSTAVLJENO',     'Večna pot 113, Ljubljana', '2026-11-13T19:00:00Z', 'tx-0005'),
    ('n-6', 'r-1', 'DOSTAVLJENO',     'Večna pot 113, Ljubljana', '2026-11-12T19:00:00Z', 'tx-0006'),
    ('n-7', 'r-1', 'PREKLICANO',      'Večna pot 113, Ljubljana', '2026-11-11T12:00:00Z', NULL),
    ('n-8', 'r-1', 'ZAVRNJENO',       'Večna pot 113, Ljubljana', '2026-11-11T13:00:00Z', NULL);

INSERT INTO postavka (narocilo_id, vrstni_red, jed_id, ime, znesek, valuta, kolicina) VALUES
    ('n-1', 0, 'j-1', 'Margherita', 9.50, 'EUR', 2),
    ('n-2', 0, 'j-1', 'Margherita', 9.50, 'EUR', 1),
    ('n-2', 1, 'j-2', 'Tiramisu',   5.00, 'EUR', 1),
    ('n-3', 0, 'j-2', 'Tiramisu',   5.00, 'EUR', 2),
    ('n-4', 0, 'j-1', 'Margherita', 9.50, 'EUR', 3),
    ('n-5', 0, 'j-1', 'Margherita', 9.50, 'EUR', 1),
    ('n-6', 0, 'j-1', 'Margherita', 9.50, 'EUR', 2),
    ('n-6', 1, 'j-2', 'Tiramisu',   5.00, 'EUR', 1),
    ('n-7', 0, 'j-2', 'Tiramisu',   5.00, 'EUR', 1),
    ('n-8', 0, 'j-1', 'Margherita', 9.50, 'EUR', 1);

INSERT INTO ocena (narocilo_id, ocena, komentar, ustvarjeno) VALUES
    ('n-6', 5, 'Odlično, še topla.', '2026-11-12T19:45:00Z');
--rollback DELETE FROM ocena WHERE narocilo_id = 'n-6'; DELETE FROM postavka WHERE narocilo_id IN ('n-1', 'n-2', 'n-3', 'n-4', 'n-5', 'n-6', 'n-7', 'n-8'); DELETE FROM narocilo WHERE id IN ('n-1', 'n-2', 'n-3', 'n-4', 'n-5', 'n-6', 'n-7', 'n-8');
