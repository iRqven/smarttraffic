-- Deve combaciare con LuogoInteresseEntity e AvvisoPubblicoEntity (ddl-auto=validate).

CREATE TABLE luogo_interesse (
    id           BIGINT           NOT NULL,
    nome         VARCHAR(255)     NOT NULL,
    tipo         VARCHAR(30)      NOT NULL,
    latitudine   DOUBLE PRECISION NOT NULL,
    longitudine  DOUBLE PRECISION NOT NULL,
    tipo_osm     VARCHAR(20)      NOT NULL,
    valore_osm   BIGINT           NOT NULL,
    CONSTRAINT pk_luogo_interesse PRIMARY KEY (id),
    -- lo stesso elemento OpenStreetMap non può comparire due volte
    CONSTRAINT uq_luogo_osm UNIQUE (tipo_osm, valore_osm)
);

CREATE TABLE avviso_pubblico (
    id                  BIGINT                   NOT NULL,
    titolo              VARCHAR(200)             NOT NULL,
    messaggio           VARCHAR(2000)            NOT NULL,
    data_pubblicazione  TIMESTAMP WITH TIME ZONE NOT NULL,
    gravita             VARCHAR(20)              NOT NULL,
    CONSTRAINT pk_avviso_pubblico PRIMARY KEY (id)
);

CREATE INDEX ix_avviso_data ON avviso_pubblico (data_pubblicazione DESC);
