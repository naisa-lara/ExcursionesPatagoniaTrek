CREATE DATABASE IF NOT EXISTS patagonia_trek CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE patagonia_trek;
-- CHARACTER SET ut8mb4: lo usamos para que el codigo pueda distinguir tildes, ñ y otros

-- COLLATE utf8mb4_unicode_ci: es para que no tengamos problemas con la sensibilidad a mayusculas y minusculas
-- y lo lea todo igual

CREATE TABLE IF NOT EXISTS responsable (
    documento             VARCHAR(10),
    nombre_completo       VARCHAR(50),
    pais                  VARCHAR(60),
    CONSTRAINT pk_responsable PRIMARY KEY (documento)
);

CREATE TABLE IF NOT EXISTS excursion(
    id                      VARCHAR(10) NOT NULL CONSTRAINT id_excursion_pk PRIMARY KEY,
    fecha_salida            DATE NOT NULL,
    participantes      INT NOT NULL,
    idioma                  VARCHAR(20) NOT NULL,
    estado                  VARCHAR(11) NOT NULL,
    documento_responsable   VARCHAR(10) NOT NULL,
    CONSTRAINT pk_excursion PRIMARY KEY (id),
    CONSTRAINT fk_excursion_responsable FOREIGN KEY (documento_responsable)
        REFERENCES responsable(documento),
    CONSTRAINT ck_excursion_participantes CHECK (cant_participantes BETWEEN 1 AND 12),
    CONSTRAINT ck_excursion_idioma CHEKC (idioma IN ('ESPAÑOL','INGLES','PORTUGUES')),
    CONSTRAINT ck_excursion_estado CHECK (estado IN ('RESERVADA','CONFIRMADA','REALIZADA','EVALUADA'))
);

CREATE TABLE trekking(
    id              VARCHAR(10) NOT NULL,
    dificultad      INT         NOT NULL,
    distancia_km    INT         NOT NULL,
    CONSTRAINT pk_trekking PRIMARY KEY (id),
    CONSTRAINT fk_trekking_excursion FOREIGN KEY (id)
        REFERENCES excursion (id) ON DELETE CASCADE,
    CONSTRAINT ck_trekking_dificultad CHECK(dificultad BETWEEN 1 AND 5),
    CONSTRAINT ck_trekking_distancia CHECK(distancia_km BETWEEN 1 AND 40)
);

CREATE TABLE navegacion(
    id              VARCHAR(10) NOT NULL,
    embarcacion     VARCHAR(12) NOT NULL,
    duracion_horas  INT         NOT NULL,
    CONSTRAINT pk_navegacion PRIMARY KEY (id),
    CONSTRAINT fk_navegacion_excursion FOREIGN KEY (id)
        REFERENCES excursion (id) ON DELETE CASCADE,
    CONSTRAINT ck_navegacion_embarcacion CHECK ( embarcacion IN ('LANCHA','CATAMARAN')),
    CONSTRAINT ck_navegacion_horas CHECK (duracion_horas BETWEEN 1 AND 8)
);


CREATE TABLE cabalgata(
    id              VARCHAR(10) NOT NULL,
    nivel_jinete    VARCHAR(15) NOT NULL,
    duracion_horas  INT         NOT NULL,
    CONSTRAINT pk_cabalgata PRIMARY KEY (id),
    CONSTRAINT fk_cabalgata_excursion FOREIGN KEY (id)
        REFERENCES excursion (id) ON DELETE CASCADE,
    CONSTRAINT ck_cabalgata_nivel CHECK (nivel_jinete IN ('PRINCIPIANTE','INTERMEDIO','AVANZADO')),
    CONSTRAINT ck_cabalgata_horas CHECK(duracion_horas BETWEEN 1 AND 6)
);

-- INSERTAR DATOS DE EJEMPLO

INSERT INTO responsable (documento, nombre_completo, pais)
VALUES
    ('12.345.678-5', 'María González Soto', 'Chile'),
    ('P1234567',     'John Miller',         'Estados Unidos');

INSERT INTO excursion (id, fecha_salida, participantes, idioma, estado, documento_responsable)
VALUES
    ('PT-TRK001', '2026-12-20', 4, 'ESPANOL',   'RESERVADA',  '12.345.678-5'),
    ('PT-NAV001', '2026-12-22', 5, 'INGLES',    'CONFIRMADA', 'P1234567'),
    ('PT-CAB001', '2026-11-30', 3, 'ESPANOL',   'REALIZADA',  '12.345.678-5'),
    ('PT-TRK002', '2026-11-10', 2, 'PORTUGUES', 'EVALUADA',   'P1234567');

INSERT INTO trekking (id, dificultad, distancia_km)
VALUES
    ('PT-TRK001', 4, 18),
    ('PT-TRK002', 2, 8);

INSERT INTO navegacion (id, embarcacion, duracion_horas)
VALUES
    ('PT-NAV001', 'CATAMARAN', 5);

INSERT INTO cabalgata (id, nivel_jinete, duracion_horas)
VALUES
    ('PT-CAB001', 'PRINCIPIANTE', 4);