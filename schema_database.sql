-- schema_database.sql — Script di costruzione del database Rubrica
-- ---------------------------------------------------------------
-- Istruzioni per l'installazione (EX-05):
--   1. Aprire il client MySQL (es. mysql -u root -p)
--   2. Eseguire questo file:  SOURCE schema_database.sql;
--      oppure da shell:       mysql -u root -p < schema_database.sql
-- ---------------------------------------------------------------

CREATE DATABASE IF NOT EXISTS rubrica
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE rubrica;

-- Tabella dei contatti
CREATE TABLE IF NOT EXISTS persona (
    id        INT AUTO_INCREMENT PRIMARY KEY,
    nome      VARCHAR(100)     NOT NULL,
    cognome   VARCHAR(100)     NOT NULL,
    indirizzo VARCHAR(255)     DEFAULT '',
    telefono  VARCHAR(20)      NOT NULL,
    eta       TINYINT UNSIGNED NOT NULL CHECK (eta BETWEEN 0 AND 120)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Tabella utenti (evoluzione extra — autenticazione)
CREATE TABLE IF NOT EXISTS utente (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(64)  NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
