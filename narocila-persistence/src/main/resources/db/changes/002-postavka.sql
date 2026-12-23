--liquibase formatted sql

--changeset matic:2
CREATE TABLE postavka (
    narocilo_id  VARCHAR(64)   NOT NULL REFERENCES narocilo(id) ON DELETE CASCADE,
    vrstni_red   INTEGER       NOT NULL,
    jed_id       VARCHAR(64)   NOT NULL,
    ime          VARCHAR(120)  NOT NULL,
    znesek       NUMERIC(10,2) NOT NULL,
    valuta       VARCHAR(3)    NOT NULL,
    kolicina     INTEGER       NOT NULL CHECK (kolicina >= 1),
    PRIMARY KEY (narocilo_id, vrstni_red)
);
--rollback DROP TABLE postavka;
