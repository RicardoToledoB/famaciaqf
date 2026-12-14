-- Ejecutar manualmente en la BD del ambiente seleccionado. No selecciona BD.
-- MySQL 8. Los padres existentes usan INT con signo; validar SHOW CREATE TABLE.
-- IF NOT EXISTS permite ejecutar en PRE (ya creado), no corrige estructuras distintas.
CREATE TABLE IF NOT EXISTS destruction_summaries (
    id BIGINT NOT NULL AUTO_INCREMENT,
    act_number VARCHAR(100) NOT NULL,
    date_destruction DATE NOT NULL,
    observation TEXT NULL,
    state VARCHAR(30) NOT NULL,
    method_destruction_id INT DEFAULT NULL,
    user_id INT DEFAULT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at TIMESTAMP NULL DEFAULT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_ds_act_number (act_number),
    CONSTRAINT fk_ds_method FOREIGN KEY (method_destruction_id) REFERENCES methods_destructions (id) ON DELETE RESTRICT,
    CONSTRAINT fk_ds_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
CREATE TABLE IF NOT EXISTS destruction_summary_items (
    id BIGINT NOT NULL AUTO_INCREMENT,
    destruction_summary_id BIGINT NOT NULL,
    destruction_header_id INT NOT NULL,
    source_act_number VARCHAR(100) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_dsi_summary_header (destruction_summary_id, destruction_header_id),
    CONSTRAINT fk_dsi_summary FOREIGN KEY (destruction_summary_id) REFERENCES destruction_summaries (id) ON DELETE RESTRICT,
    CONSTRAINT fk_dsi_header FOREIGN KEY (destruction_header_id) REFERENCES destructions_headers (id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
