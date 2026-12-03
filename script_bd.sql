-- Script de la base de datos de AgendaCitas (SQLite: bd_personas.db)
-- No es obligatorio ejecutarlo: la aplicación crea estas tablas al iniciar
-- (ver conexion/Conexion.java).

PRAGMA foreign_keys = ON;

CREATE TABLE IF NOT EXISTS Persona (
    id       INTEGER PRIMARY KEY AUTOINCREMENT,
    nombres  TEXT NOT NULL,
    correo   TEXT,
    telefono TEXT
);

CREATE TABLE IF NOT EXISTS Cita (
    id         INTEGER PRIMARY KEY AUTOINCREMENT,
    persona_id INTEGER NOT NULL,
    fecha      TEXT NOT NULL,              -- formato AAAA-MM-DD
    hora       TEXT NOT NULL,              -- formato HH:mm
    motivo     TEXT,
    estado     TEXT NOT NULL DEFAULT 'Pendiente',  -- Pendiente, Confirmada, Completada, Cancelada
    FOREIGN KEY (persona_id) REFERENCES Persona(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS Usuario (
    id     INTEGER PRIMARY KEY AUTOINCREMENT,
    nombre TEXT NOT NULL,
    clave  TEXT NOT NULL,
    rol    TEXT NOT NULL DEFAULT 'admin'
);

-- Usuario administrador por defecto
INSERT INTO Usuario (nombre, clave, rol)
SELECT 'admin', 'admin123', 'admin'
WHERE NOT EXISTS (SELECT 1 FROM Usuario WHERE nombre = 'admin');
