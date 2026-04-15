-- init.sql — Schema iniziale Rubrica
-- Eseguito automaticamente da MySQL al primo avvio del container Docker.
-- Corrisponde al contenuto di schema_database.sql (EX-05).
-- Le istruzioni IF NOT EXISTS rendono lo script idempotente.

CREATE DATABASE IF NOT EXISTS rubrica
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE rubrica;

CREATE TABLE IF NOT EXISTS persona (
    id        INT AUTO_INCREMENT PRIMARY KEY,
    nome      VARCHAR(100)  NOT NULL,
    cognome   VARCHAR(100)  NOT NULL,
    indirizzo VARCHAR(255)  DEFAULT '',
    telefono  VARCHAR(20)   NOT NULL,
    eta       TINYINT UNSIGNED NOT NULL CHECK (eta BETWEEN 0 AND 120)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Tabella utenti — usata solo dall'evoluzione extra EX-02 (autenticazione)
CREATE TABLE IF NOT EXISTS utente (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(64)  NOT NULL   -- SHA-256 hex (64 caratteri)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
