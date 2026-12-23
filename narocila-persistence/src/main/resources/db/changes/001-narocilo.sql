--liquibase formatted sql

--changeset matic:1
CREATE TABLE narocilo (
    id               VARCHAR(64)  PRIMARY KEY,
    restavracija_id  VARCHAR(64)  NOT NULL,
    status           VARCHAR(20)  NOT NULL CHECK (status IN ('CAKA_NA_SPREJEM', 'SPREJETO', 'PLACANO',
                                      'V_DOSTAVI', 'DOSTAVLJENO', 'ZAVRNJENO', 'PREKLICANO')),
    naslov_dostave   VARCHAR(200) NOT NULL,
    ustvarjeno       TIMESTAMP WITH TIME ZONE NOT NULL,
    transakcija_id   VARCHAR(64),
    placilni_kljuc   UUID         UNIQUE,
    verzija          BIGINT       NOT NULL DEFAULT 0
);
CREATE INDEX narocilo_restavracija ON narocilo (restavracija_id);
--rollback DROP TABLE narocilo;
