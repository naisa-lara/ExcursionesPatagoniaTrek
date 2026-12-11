CREATE DATABASE IF NOT EXISTS bd_patagonia_trek CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- CHARACTER SET ut8mb4: lo usamos para que el codigo pueda distinguir tildes, ñ y otros

-- COLLATE utf8mb4_unicode_ci: es para que no tengamos problemas con la sensibilidad a mayusculas y minusculas
-- y lo lea todo igual

CREATE TABLE IF NOT EXISTS responsable (
  documento             VARCHAR(10),
  nombre_completo       VARCHAR(50),
  pais                  VARCHAR(60)
);

CREATE TABLE IF NOT EXISTS excurcion_trek (
    id                      VARCHAR(10) NOT NULL CONSTRAINT id_excursion_pk PRIMARY KEY,
    tipo                    VARCHAR(3) NOT NULL,
    fecha_salida            DATE NOT NULL,
    cant_participantes      INT NOT NULL,
    idioma                  VARCHAR(20) NOT NULL,
    estado                  VARCHAR(11) NOT NULL,
    documento_responsable   VARCHAR(10) NOT NULL,
    dificultad              INT NULL,
    distancia_km            INT NULL,
    embarcacion             VARCHAR(10) NULL,
    duracion_horas          INT NULL,
    nivel_jinete            VARCHAR(15),
    CONSTRAINT fk_responsable_exc FOREIGN KEY (documento_responsable)
    REFERENCES responsable(documento),
    CONSTRAINT ck_participantes CHECK (cant_participantes BETWEEN 1 AND 12)
);