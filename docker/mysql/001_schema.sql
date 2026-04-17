CREATE TABLE IF NOT EXISTS station (
  id BIGINT NOT NULL AUTO_INCREMENT,
  station_id VARCHAR(32) NOT NULL,
  label VARCHAR(128) NULL,
  x DOUBLE NULL,
  y DOUBLE NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_station_station_id (station_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS rfid_tag (
  id BIGINT NOT NULL AUTO_INCREMENT,
  epc VARCHAR(96) NOT NULL,
  station_fk BIGINT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_rfid_tag_epc (epc),
  KEY idx_rfid_tag_station_fk (station_fk),
  CONSTRAINT fk_rfid_tag_station
    FOREIGN KEY (station_fk) REFERENCES station (id)
    ON UPDATE CASCADE
    ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS product (
  id BIGINT NOT NULL AUTO_INCREMENT,
  product_code VARCHAR(64) NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_product_code (product_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS product_binding (
  id BIGINT NOT NULL AUTO_INCREMENT,
  product_fk BIGINT NOT NULL,
  tag_fk BIGINT NOT NULL,
  station_fk BIGINT NOT NULL,
  updated_at BIGINT NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_binding_product (product_fk),
  UNIQUE KEY uk_binding_tag (tag_fk),
  KEY idx_binding_station_fk (station_fk),
  CONSTRAINT fk_binding_product
    FOREIGN KEY (product_fk) REFERENCES product (id)
    ON UPDATE CASCADE
    ON DELETE CASCADE,
  CONSTRAINT fk_binding_tag
    FOREIGN KEY (tag_fk) REFERENCES rfid_tag (id)
    ON UPDATE CASCADE
    ON DELETE CASCADE,
  CONSTRAINT fk_binding_station
    FOREIGN KEY (station_fk) REFERENCES station (id)
    ON UPDATE CASCADE
    ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
