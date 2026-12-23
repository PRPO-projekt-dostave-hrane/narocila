--liquibase formatted sql

--changeset matic:3
CREATE TABLE ocena (
    narocilo_id  VARCHAR(64)  PRIMARY KEY REFERENCES narocilo(id) ON DELETE CASCADE,
    ocena        INTEGER      NOT NULL CHECK (ocena BETWEEN 1 AND 5),
    komentar     VARCHAR(500),
    ustvarjeno   TIMESTAMP WITH TIME ZONE NOT NULL
);
--rollback DROP TABLE ocena;
