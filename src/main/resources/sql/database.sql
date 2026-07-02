-- ============================================================
-- Sistema de Control de Estacionamiento
-- Tecnologico de Estudios Superiores de Tianguistenco
-- Ingenieria en Sistemas Computacionales
-- ============================================================

CREATE DATABASE IF NOT EXISTS estacionamiento_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE estacionamiento_db;

-- ------------------------------------------------------------
-- Tabla: usuarios
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS usuarios (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(50)  NOT NULL UNIQUE,
    password_hash VARCHAR(64)  NOT NULL,
    nombre        VARCHAR(100) NOT NULL,
    rol           ENUM('ADMIN','OPERADOR') NOT NULL DEFAULT 'OPERADOR',
    activo        TINYINT(1) DEFAULT 1,
    created_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- Tabla: tarifas
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS tarifas (
    id               INT AUTO_INCREMENT PRIMARY KEY,
    nombre           VARCHAR(50) NOT NULL,
    tipo_vehiculo    ENUM('AUTO','MOTO','CAMION') NOT NULL,
    precio_hora      DECIMAL(10,2) NOT NULL,
    precio_fraccion  DECIMAL(10,2) NOT NULL COMMENT 'Cargo minimo (primeros 15 min)',
    activo           TINYINT(1) DEFAULT 1
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- Tabla: espacios
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS espacios (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    numero     VARCHAR(10) NOT NULL UNIQUE,
    tipo       ENUM('AUTO','MOTO','CAMION') NOT NULL,
    disponible TINYINT(1) DEFAULT 1,
    nivel      INT DEFAULT 1
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- Tabla: vehiculos
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS vehiculos (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    placa      VARCHAR(20) NOT NULL UNIQUE,
    tipo       ENUM('AUTO','MOTO','CAMION') NOT NULL,
    marca      VARCHAR(50),
    modelo     VARCHAR(50),
    color      VARCHAR(30),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- Tabla: tickets
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS tickets (
    id                  INT AUTO_INCREMENT PRIMARY KEY,
    numero_ticket       VARCHAR(25) NOT NULL UNIQUE,
    vehiculo_id         INT NOT NULL,
    espacio_id          INT NOT NULL,
    usuario_entrada_id  INT NOT NULL,
    usuario_salida_id   INT,
    hora_entrada        DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    hora_salida         DATETIME,
    estado              ENUM('ACTIVO','PAGADO','ANULADO') DEFAULT 'ACTIVO',
    FOREIGN KEY (vehiculo_id)        REFERENCES vehiculos(id),
    FOREIGN KEY (espacio_id)         REFERENCES espacios(id),
    FOREIGN KEY (usuario_entrada_id) REFERENCES usuarios(id),
    FOREIGN KEY (usuario_salida_id)  REFERENCES usuarios(id)
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- Tabla: pagos
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS pagos (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    ticket_id    INT NOT NULL UNIQUE,
    tarifa_id    INT NOT NULL,
    horas        DECIMAL(10,2) NOT NULL,
    monto        DECIMAL(10,2) NOT NULL,
    metodo_pago  ENUM('EFECTIVO','TARJETA') NOT NULL DEFAULT 'EFECTIVO',
    fecha_pago   DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (ticket_id)  REFERENCES tickets(id),
    FOREIGN KEY (tarifa_id)  REFERENCES tarifas(id)
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- Indices para optimizacion de consultas
-- ------------------------------------------------------------
CREATE INDEX idx_tickets_estado       ON tickets(estado);
CREATE INDEX idx_tickets_hora_entrada ON tickets(hora_entrada);
CREATE INDEX idx_vehiculos_placa      ON vehiculos(placa);
CREATE INDEX idx_espacios_disp_tipo   ON espacios(disponible, tipo);
CREATE INDEX idx_pagos_fecha          ON pagos(fecha_pago);

-- ------------------------------------------------------------
-- Vista: tickets activos con datos completos (JOIN optimizado)
-- ------------------------------------------------------------
CREATE OR REPLACE VIEW vista_tickets_activos AS
SELECT
    t.id,
    t.numero_ticket,
    v.placa,
    v.tipo                                               AS tipo_vehiculo,
    v.marca,
    v.color,
    e.numero                                             AS espacio,
    e.nivel,
    t.hora_entrada,
    u.nombre                                             AS operador_entrada,
    TIMESTAMPDIFF(MINUTE, t.hora_entrada, NOW())         AS minutos_transcurridos
FROM tickets t
JOIN vehiculos v ON t.vehiculo_id    = v.id
JOIN espacios  e ON t.espacio_id     = e.id
JOIN usuarios  u ON t.usuario_entrada_id = u.id
WHERE t.estado = 'ACTIVO';

-- ------------------------------------------------------------
-- Vista: reporte diario de ingresos
-- ------------------------------------------------------------
CREATE OR REPLACE VIEW vista_reporte_diario AS
SELECT
    DATE(p.fecha_pago)                                                    AS fecha,
    COUNT(p.id)                                                           AS total_vehiculos,
    SUM(p.monto)                                                          AS total_ingresos,
    ROUND(AVG(p.horas), 2)                                               AS promedio_horas,
    SUM(CASE WHEN p.metodo_pago = 'EFECTIVO' THEN p.monto ELSE 0 END)   AS ingresos_efectivo,
    SUM(CASE WHEN p.metodo_pago = 'TARJETA'  THEN p.monto ELSE 0 END)   AS ingresos_tarjeta
FROM pagos p
GROUP BY DATE(p.fecha_pago)
ORDER BY fecha DESC;

-- ------------------------------------------------------------
-- Datos iniciales
-- ------------------------------------------------------------

-- Usuarios (password: admin123 / op123 en SHA-256)
INSERT IGNORE INTO usuarios (username, password_hash, nombre, rol) VALUES
('admin',     SHA2('admin123', 256), 'Administrador',      'ADMIN'),
('operador1', SHA2('op123',    256), 'Operador Principal', 'OPERADOR');

-- Tarifas
INSERT IGNORE INTO tarifas (nombre, tipo_vehiculo, precio_hora, precio_fraccion) VALUES
('Tarifa Auto',   'AUTO',   20.00, 10.00),
('Tarifa Moto',   'MOTO',   10.00,  5.00),
('Tarifa Camion', 'CAMION', 40.00, 20.00);

-- Espacios – Nivel 1: 10 autos, 5 motos, 3 camiones / Nivel 2: 10 autos
INSERT IGNORE INTO espacios (numero, tipo, nivel) VALUES
('A-01','AUTO',1),('A-02','AUTO',1),('A-03','AUTO',1),('A-04','AUTO',1),('A-05','AUTO',1),
('A-06','AUTO',1),('A-07','AUTO',1),('A-08','AUTO',1),('A-09','AUTO',1),('A-10','AUTO',1),
('A-11','AUTO',2),('A-12','AUTO',2),('A-13','AUTO',2),('A-14','AUTO',2),('A-15','AUTO',2),
('A-16','AUTO',2),('A-17','AUTO',2),('A-18','AUTO',2),('A-19','AUTO',2),('A-20','AUTO',2),
('M-01','MOTO',1),('M-02','MOTO',1),('M-03','MOTO',1),('M-04','MOTO',1),('M-05','MOTO',1),
('C-01','CAMION',1),('C-02','CAMION',1),('C-03','CAMION',1);
