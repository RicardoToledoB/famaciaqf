-- ==========================================================
-- Farmacia QF / Ley 20.000
-- Crear tabla para documentos adjuntos a análisis
-- Seguro para producción: NO borra datos, NO reinicia base, NO recrea tablas existentes.
-- ==========================================================

CREATE TABLE IF NOT EXISTS analysis_documents (
    id INT NOT NULL AUTO_INCREMENT,
    user_id INT NULL,
    analysis_id INT NULL,
    description VARCHAR(255) NULL,
    size BIGINT NULL,
    path VARCHAR(255) NULL,
    type VARCHAR(255) NULL,
    name VARCHAR(255) NULL,
    created_at DATETIME(6) NULL,
    updated_at DATETIME(6) NULL,
    deleted_at DATETIME(6) NULL,
    PRIMARY KEY (id),
    INDEX idx_analysis_documents_user_id (user_id),
    INDEX idx_analysis_documents_analysis_id (analysis_id),
    CONSTRAINT fk_analysis_documents_user
        FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT fk_analysis_documents_analysis
        FOREIGN KEY (analysis_id) REFERENCES analysis (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
