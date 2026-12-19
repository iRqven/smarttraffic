-- Tabella separata da "utente": il dominio Utente non conosce segreti.

CREATE TABLE credenziale_utente (
    id_utente      BIGINT       NOT NULL,
    password_hash  VARCHAR(255) NOT NULL,
    CONSTRAINT pk_credenziale_utente PRIMARY KEY (id_utente),
    CONSTRAINT fk_credenziale_utente_utente FOREIGN KEY (id_utente) REFERENCES utente (id)
);

ALTER TABLE utente ADD CONSTRAINT uq_utente_email UNIQUE (email);
