
-- =====================================
-- BASE DE DATOS FITCONTROL
-- Sistema de Gestion de Gimnasio
-- =====================================

CREATE DATABASE IF NOT EXISTS fitcontrol;

USE fitcontrol;

-- =====================================
-- TABLA SOCIO
-- =====================================

CREATE TABLE IF NOT EXISTS socio (
                                     id_socio INT AUTO_INCREMENT PRIMARY KEY,
                                     rut VARCHAR(15) NOT NULL UNIQUE,
    nombre VARCHAR(100) NOT NULL,
    telefono VARCHAR(9) NOT NULL,
    correo VARCHAR(100) NOT NULL
    );

-- =====================================
-- TABLA MEMBRESIA
-- =====================================

CREATE TABLE IF NOT EXISTS membresia (
                                         id_membresia INT AUTO_INCREMENT PRIMARY KEY,
                                         codigo VARCHAR(20) NOT NULL UNIQUE,
    fecha_inicio DATE NOT NULL,
    duracion_meses INT NOT NULL,
    estado VARCHAR(20) NOT NULL,
    tipo VARCHAR(20) NOT NULL,
    clases_grupales INT DEFAULT 0,
    clases_personalizadas INT DEFAULT 0,
    acceso_maquinas BOOLEAN NOT NULL DEFAULT FALSE,
    asesoria_nutricional BOOLEAN NOT NULL DEFAULT FALSE,
    id_socio INT NOT NULL,

    CONSTRAINT fk_membresia_socio
    FOREIGN KEY (id_socio)
    REFERENCES socio(id_socio),

    CONSTRAINT chk_duracion
    CHECK (duracion_meses BETWEEN 1 AND 24),

    CONSTRAINT chk_estado
    CHECK (estado IN ('Pendiente', 'Activa', 'Suspendida', 'Finalizada')),

    CONSTRAINT chk_tipo
    CHECK (tipo IN ('Basica', 'Premium')),

    CONSTRAINT chk_clases
    CHECK (
(tipo = 'Basica'
 AND clases_grupales BETWEEN 0 AND 12
 AND clases_personalizadas = 0)
    OR
(tipo = 'Premium'
 AND clases_personalizadas BETWEEN 0 AND 20
 AND clases_grupales = 0)
    )
    );
