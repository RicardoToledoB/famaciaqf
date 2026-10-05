-- Script incremental para agregar trazabilidad de cambios de análisis Ley 20.000.
-- Seguro para producción: no borra datos, no recrea tablas existentes, no reinicia la base.
-- MySQL usa JSON. JSONB es propio de PostgreSQL.

CREATE TABLE IF NOT EXISTS macroanalysis_history (
    id INT NOT NULL AUTO_INCREMENT,
    analysis_id INT NULL,
    old_data JSON NULL,
    new_data JSON NULL,
    changed_by_user_id INT NULL,
    change_reason TEXT NULL,
    changed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    INDEX idx_macroanalysis_history_analysis_id (analysis_id),
    INDEX idx_macroanalysis_history_user_id (changed_by_user_id),
    INDEX idx_macroanalysis_history_changed_at (changed_at),
    CONSTRAINT fk_macroanalysis_history_analysis
        FOREIGN KEY (analysis_id) REFERENCES analysis(id),
    CONSTRAINT fk_macroanalysis_history_user
        FOREIGN KEY (changed_by_user_id) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS microanalysis_history (
    id INT NOT NULL AUTO_INCREMENT,
    microanalysis_id INT NULL,
    analysis_id INT NULL,
    old_data JSON NULL,
    new_data JSON NULL,
    changed_by_user_id INT NULL,
    change_reason TEXT NULL,
    changed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    INDEX idx_microanalysis_history_microanalysis_id (microanalysis_id),
    INDEX idx_microanalysis_history_analysis_id (analysis_id),
    INDEX idx_microanalysis_history_user_id (changed_by_user_id),
    INDEX idx_microanalysis_history_changed_at (changed_at),
    CONSTRAINT fk_microanalysis_history_microanalysis
        FOREIGN KEY (microanalysis_id) REFERENCES microanalysis(id),
    CONSTRAINT fk_microanalysis_history_analysis
        FOREIGN KEY (analysis_id) REFERENCES analysis(id),
    CONSTRAINT fk_microanalysis_history_user
        FOREIGN KEY (changed_by_user_id) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS chemical_test_history (
    id INT NOT NULL AUTO_INCREMENT,
    chemical_test_id INT NULL,
    analysis_id INT NULL,
    old_data JSON NULL,
    new_data JSON NULL,
    changed_by_user_id INT NULL,
    change_reason TEXT NULL,
    changed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    INDEX idx_chemical_test_history_chemical_test_id (chemical_test_id),
    INDEX idx_chemical_test_history_analysis_id (analysis_id),
    INDEX idx_chemical_test_history_user_id (changed_by_user_id),
    INDEX idx_chemical_test_history_changed_at (changed_at),
    CONSTRAINT fk_chemical_test_history_chemical_test
        FOREIGN KEY (chemical_test_id) REFERENCES chemical_tests(id),
    CONSTRAINT fk_chemical_test_history_analysis
        FOREIGN KEY (analysis_id) REFERENCES analysis(id),
    CONSTRAINT fk_chemical_test_history_user
        FOREIGN KEY (changed_by_user_id) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
