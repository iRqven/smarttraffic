-- Deve combaciare con le entity JPA (infrastruttura.jpa): in produzione Hibernate usa ddl-auto=validate.

CREATE TABLE utente (
    id      BIGINT       NOT NULL,
    nome    VARCHAR(255) NOT NULL,
    email   VARCHAR(255) NOT NULL,
    ruolo   VARCHAR(30)  NOT NULL,
    CONSTRAINT pk_utente PRIMARY KEY (id)
);

CREATE TABLE tratto_stradale (
    id                   BIGINT       NOT NULL,
    versione             BIGINT,
    nome                 VARCHAR(255) NOT NULL,
    tipo_osm             VARCHAR(20)  NOT NULL,
    valore_osm           BIGINT       NOT NULL,
    limite_velocita_kmh  INTEGER      NOT NULL,
    stato                VARCHAR(20)  NOT NULL,
    chiusura_manuale     BOOLEAN      NOT NULL,
    CONSTRAINT pk_tratto_stradale PRIMARY KEY (id),
    -- lo stesso elemento OpenStreetMap non può essere importato due volte
    CONSTRAINT uq_tratto_osm UNIQUE (tipo_osm, valore_osm)
);

CREATE TABLE tratto_punto (
    id_tratto   BIGINT           NOT NULL,
    posizione   INTEGER          NOT NULL,
    latitudine  DOUBLE PRECISION NOT NULL,
    longitudine DOUBLE PRECISION NOT NULL,
    CONSTRAINT pk_tratto_punto PRIMARY KEY (id_tratto, posizione),
    CONSTRAINT fk_tratto_punto_tratto FOREIGN KEY (id_tratto) REFERENCES tratto_stradale (id)
);

CREATE TABLE segnalazione (
    id                   BIGINT                   NOT NULL,
    versione             BIGINT,
    id_autore            BIGINT                   NOT NULL,
    id_tratto            BIGINT                   NOT NULL,
    tipo                 VARCHAR(40)              NOT NULL,
    latitudine           DOUBLE PRECISION         NOT NULL,
    longitudine          DOUBLE PRECISION         NOT NULL,
    descrizione          VARCHAR(1000)            NOT NULL,
    data_invio           TIMESTAMP WITH TIME ZONE NOT NULL,
    stato                VARCHAR(20)              NOT NULL,
    motivazione_rifiuto  VARCHAR(1000),
    id_intervento        BIGINT,
    CONSTRAINT pk_segnalazione PRIMARY KEY (id)
);

CREATE INDEX ix_segnalazione_tratto    ON segnalazione (id_tratto);
CREATE INDEX ix_segnalazione_intervento ON segnalazione (id_intervento);

CREATE TABLE squadra_operativa (
    id             BIGINT       NOT NULL,
    versione       BIGINT,
    nome           VARCHAR(255) NOT NULL,
    disponibilita  VARCHAR(20)  NOT NULL,
    CONSTRAINT pk_squadra_operativa PRIMARY KEY (id)
);

CREATE TABLE squadra_membro (
    id_squadra  BIGINT NOT NULL,
    id_utente   BIGINT NOT NULL,
    CONSTRAINT pk_squadra_membro PRIMARY KEY (id_squadra, id_utente),
    CONSTRAINT fk_squadra_membro_squadra FOREIGN KEY (id_squadra) REFERENCES squadra_operativa (id)
);

CREATE TABLE intervento (
    id                  BIGINT                   NOT NULL,
    versione            BIGINT,
    id_tratto           BIGINT                   NOT NULL,
    priorita            VARCHAR(20)              NOT NULL,
    inizio_pianificato  TIMESTAMP WITH TIME ZONE NOT NULL,
    fine_pianificata    TIMESTAMP WITH TIME ZONE NOT NULL,
    stato               VARCHAR(20)              NOT NULL,
    id_squadra          BIGINT,
    attivita_svolte     VARCHAR(2000),
    criticita_residue   VARCHAR(2000),
    CONSTRAINT pk_intervento PRIMARY KEY (id)
);

CREATE INDEX ix_intervento_tratto ON intervento (id_tratto);

CREATE TABLE intervento_segnalazione (
    id_intervento    BIGINT NOT NULL,
    id_segnalazione  BIGINT NOT NULL,
    CONSTRAINT pk_intervento_segnalazione PRIMARY KEY (id_intervento, id_segnalazione),
    CONSTRAINT fk_intervento_segnalazione_intervento FOREIGN KEY (id_intervento) REFERENCES intervento (id)
);
