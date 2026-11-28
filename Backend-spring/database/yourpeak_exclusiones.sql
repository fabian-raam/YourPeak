-- Agrega las alergias y preferencias alimentarias a una base existente.
USE yourpeak_db;

-- Alergias y preferencias alimentarias del cliente: la IA no sugiere estos alimentos.
CREATE TABLE IF NOT EXISTS exclusion_alimentaria (
  id_exclusion     BIGINT       NOT NULL AUTO_INCREMENT,
  id_cliente       BIGINT       NOT NULL,
  nombre           VARCHAR(80)  NOT NULL,
  tipo             VARCHAR(15)  NOT NULL,
  fecha_registro   DATETIME     NOT NULL,
  PRIMARY KEY (id_exclusion),
  KEY idx_exclusion_cliente (id_cliente),
  CONSTRAINT fk_exclusion_cliente FOREIGN KEY (id_cliente) REFERENCES cliente (id_cliente),
  CONSTRAINT ck_exclusion_tipo CHECK (tipo IN ('ALERGIA', 'PREFERENCIA'))
) ENGINE=InnoDB;
