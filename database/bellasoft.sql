-- =====================================================
-- BellaSoft - Sistema de gestión para clínica estética
-- Motor: MySQL / MariaDB (InnoDB, utf8mb4)
-- Importar desde phpMyAdmin (pestaña Importar o SQL)
-- =====================================================

CREATE DATABASE IF NOT EXISTS bellasoft
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE bellasoft;

SET FOREIGN_KEY_CHECKS = 0;

-- =====================================================
-- 1. SEGURIDAD Y CONFIGURACIÓN
-- =====================================================

CREATE TABLE roles (
  id_rol       INT AUTO_INCREMENT PRIMARY KEY,
  nombre       VARCHAR(50)  NOT NULL UNIQUE,
  descripcion  VARCHAR(200)
) ENGINE=InnoDB;

CREATE TABLE permisos (
  id_permiso  INT AUTO_INCREMENT PRIMARY KEY,
  modulo      VARCHAR(50) NOT NULL,
  accion      VARCHAR(30) NOT NULL,
  UNIQUE KEY uq_modulo_accion (modulo, accion)
) ENGINE=InnoDB;

CREATE TABLE rol_permiso (
  id_rol      INT NOT NULL,
  id_permiso  INT NOT NULL,
  PRIMARY KEY (id_rol, id_permiso),
  CONSTRAINT fk_rp_rol     FOREIGN KEY (id_rol)     REFERENCES roles(id_rol)       ON DELETE CASCADE,
  CONSTRAINT fk_rp_permiso FOREIGN KEY (id_permiso) REFERENCES permisos(id_permiso) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE usuarios (
  id_usuario     INT AUTO_INCREMENT PRIMARY KEY,
  id_rol         INT NOT NULL,
  nombres        VARCHAR(100) NOT NULL,
  apellidos      VARCHAR(100) NOT NULL,
  email          VARCHAR(120) NOT NULL UNIQUE,
  password_hash  VARCHAR(255) NOT NULL,
  telefono       VARCHAR(20),
  activo         TINYINT(1) NOT NULL DEFAULT 1,
  ultimo_acceso  DATETIME NULL,
  created_at     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_usuario_rol FOREIGN KEY (id_rol) REFERENCES roles(id_rol)
) ENGINE=InnoDB;

-- =====================================================
-- 2. PACIENTES
-- =====================================================

CREATE TABLE pacientes (
  id_paciente                   INT AUTO_INCREMENT PRIMARY KEY,
  tipo_documento                ENUM('CC','TI','CE','PA','RC') NOT NULL,
  numero_documento              VARCHAR(20) NOT NULL,
  nombres                       VARCHAR(100) NOT NULL,
  apellidos                     VARCHAR(100) NOT NULL,
  fecha_nacimiento              DATE NOT NULL,
  sexo                          ENUM('Femenino','Masculino','Otro') NULL,
  telefono                      VARCHAR(20),
  email                         VARCHAR(120),
  direccion                     VARCHAR(150),
  ciudad                        VARCHAR(80),
  contacto_emergencia_nombre    VARCHAR(100),
  contacto_emergencia_telefono  VARCHAR(20),
  estado                        ENUM('Activo','Inactivo') NOT NULL DEFAULT 'Activo',
  observaciones                 TEXT,
  acepta_tratamiento_datos      TINYINT(1) NOT NULL DEFAULT 0,
  fecha_registro                DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  created_by                    INT NULL,
  UNIQUE KEY uq_documento (tipo_documento, numero_documento),
  KEY idx_paciente_nombre (apellidos, nombres),
  CONSTRAINT fk_paciente_usuario FOREIGN KEY (created_by) REFERENCES usuarios(id_usuario) ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE TABLE historia_clinica (
  id_historia            INT AUTO_INCREMENT PRIMARY KEY,
  id_paciente            INT NOT NULL UNIQUE,
  alergias               TEXT,
  enfermedades_previas   TEXT,
  medicamentos_actuales  TEXT,
  cirugias_previas       TEXT,
  embarazo_lactancia     TINYINT(1) NOT NULL DEFAULT 0,
  tipo_piel              VARCHAR(50),
  updated_at             DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_historia_paciente FOREIGN KEY (id_paciente) REFERENCES pacientes(id_paciente)
) ENGINE=InnoDB;

-- =====================================================
-- 3. TRATAMIENTOS
-- =====================================================

CREATE TABLE categorias_tratamiento (
  id_categoria  INT AUTO_INCREMENT PRIMARY KEY,
  nombre        VARCHAR(80) NOT NULL UNIQUE,
  descripcion   VARCHAR(200)
) ENGINE=InnoDB;

CREATE TABLE tratamientos (
  id_tratamiento                INT AUTO_INCREMENT PRIMARY KEY,
  id_categoria                  INT NOT NULL,
  nombre                        VARCHAR(120) NOT NULL,
  descripcion                   TEXT,
  duracion_minutos              INT NOT NULL DEFAULT 60,
  precio_base                   DECIMAL(12,2) NOT NULL DEFAULT 0,
  numero_sesiones_recomendadas  INT NOT NULL DEFAULT 1,
  requiere_consentimiento       TINYINT(1) NOT NULL DEFAULT 0,
  activo                        TINYINT(1) NOT NULL DEFAULT 1,
  CONSTRAINT fk_trat_categoria FOREIGN KEY (id_categoria) REFERENCES categorias_tratamiento(id_categoria)
) ENGINE=InnoDB;

CREATE TABLE paciente_tratamiento (
  id_paciente_tratamiento  INT AUTO_INCREMENT PRIMARY KEY,
  id_paciente              INT NOT NULL,
  id_tratamiento           INT NOT NULL,
  id_profesional           INT NOT NULL,
  fecha_inicio             DATE NOT NULL,
  sesiones_totales         INT NOT NULL DEFAULT 1,
  sesiones_realizadas      INT NOT NULL DEFAULT 0,
  estado                   ENUM('En curso','Finalizado','Cancelado') NOT NULL DEFAULT 'En curso',
  notas                    TEXT,
  CONSTRAINT fk_pt_paciente    FOREIGN KEY (id_paciente)    REFERENCES pacientes(id_paciente),
  CONSTRAINT fk_pt_tratamiento FOREIGN KEY (id_tratamiento) REFERENCES tratamientos(id_tratamiento),
  CONSTRAINT fk_pt_profesional FOREIGN KEY (id_profesional) REFERENCES usuarios(id_usuario)
) ENGINE=InnoDB;

CREATE TABLE consentimientos (
  id_consentimiento  INT AUTO_INCREMENT PRIMARY KEY,
  id_paciente        INT NOT NULL,
  id_tratamiento     INT NOT NULL,
  fecha_firma        DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  archivo_url        VARCHAR(255),
  CONSTRAINT fk_cons_paciente    FOREIGN KEY (id_paciente)    REFERENCES pacientes(id_paciente),
  CONSTRAINT fk_cons_tratamiento FOREIGN KEY (id_tratamiento) REFERENCES tratamientos(id_tratamiento)
) ENGINE=InnoDB;

-- =====================================================
-- 4. CITAS
-- =====================================================

CREATE TABLE citas (
  id_cita             INT AUTO_INCREMENT PRIMARY KEY,
  id_paciente         INT NOT NULL,
  id_tratamiento      INT NOT NULL,
  id_profesional      INT NOT NULL,
  fecha               DATE NOT NULL,
  hora_inicio         TIME NOT NULL,
  hora_fin            TIME NOT NULL,
  estado              ENUM('Programada','Confirmada','Atendida','Cancelada','No asistió') NOT NULL DEFAULT 'Programada',
  motivo_cancelacion  VARCHAR(200),
  observaciones       TEXT,
  created_by          INT NULL,
  created_at          DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at          DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  -- Evita dos citas del mismo profesional a la misma hora de inicio.
  -- Nota: también bloquea reagendar en un horario con una cita cancelada;
  -- para ese caso, valida en el código (PHP) en vez de usar este índice.
  UNIQUE KEY uq_profesional_horario (id_profesional, fecha, hora_inicio),
  KEY idx_cita_fecha (fecha),
  CONSTRAINT fk_cita_paciente    FOREIGN KEY (id_paciente)    REFERENCES pacientes(id_paciente),
  CONSTRAINT fk_cita_tratamiento FOREIGN KEY (id_tratamiento) REFERENCES tratamientos(id_tratamiento),
  CONSTRAINT fk_cita_profesional FOREIGN KEY (id_profesional) REFERENCES usuarios(id_usuario),
  CONSTRAINT fk_cita_creador     FOREIGN KEY (created_by)     REFERENCES usuarios(id_usuario) ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE TABLE sesiones_tratamiento (
  id_sesion                INT AUTO_INCREMENT PRIMARY KEY,
  id_paciente_tratamiento  INT NOT NULL,
  id_cita                  INT NULL,
  fecha                    DATETIME NOT NULL,
  productos_utilizados     TEXT,
  zona_tratada             VARCHAR(100),
  observaciones            TEXT,
  foto_antes_url           VARCHAR(255),
  foto_despues_url         VARCHAR(255),
  CONSTRAINT fk_ses_pt   FOREIGN KEY (id_paciente_tratamiento) REFERENCES paciente_tratamiento(id_paciente_tratamiento),
  CONSTRAINT fk_ses_cita FOREIGN KEY (id_cita) REFERENCES citas(id_cita) ON DELETE SET NULL
) ENGINE=InnoDB;

-- =====================================================
-- 5. FACTURACIÓN
-- =====================================================

CREATE TABLE facturas (
  id_factura      INT AUTO_INCREMENT PRIMARY KEY,
  numero_factura  VARCHAR(20) NOT NULL UNIQUE,
  id_paciente     INT NOT NULL,
  fecha_emision   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  subtotal        DECIMAL(12,2) NOT NULL DEFAULT 0,
  descuento       DECIMAL(12,2) NOT NULL DEFAULT 0,
  impuesto        DECIMAL(12,2) NOT NULL DEFAULT 0,
  total           DECIMAL(12,2) NOT NULL DEFAULT 0,
  estado_pago     ENUM('Pendiente','Parcial','Pagada','Anulada') NOT NULL DEFAULT 'Pendiente',
  created_by      INT NULL,
  CONSTRAINT fk_fac_paciente FOREIGN KEY (id_paciente) REFERENCES pacientes(id_paciente),
  CONSTRAINT fk_fac_usuario  FOREIGN KEY (created_by)  REFERENCES usuarios(id_usuario) ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE TABLE factura_detalle (
  id_detalle       INT AUTO_INCREMENT PRIMARY KEY,
  id_factura       INT NOT NULL,
  id_tratamiento   INT NULL,
  descripcion      VARCHAR(200) NOT NULL,
  cantidad         INT NOT NULL DEFAULT 1,
  precio_unitario  DECIMAL(12,2) NOT NULL,
  subtotal         DECIMAL(12,2) NOT NULL,
  CONSTRAINT fk_det_factura     FOREIGN KEY (id_factura)     REFERENCES facturas(id_factura) ON DELETE CASCADE,
  CONSTRAINT fk_det_tratamiento FOREIGN KEY (id_tratamiento) REFERENCES tratamientos(id_tratamiento) ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE TABLE pagos (
  id_pago         INT AUTO_INCREMENT PRIMARY KEY,
  id_factura      INT NOT NULL,
  fecha_pago      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  monto           DECIMAL(12,2) NOT NULL,
  metodo_pago     ENUM('Efectivo','Tarjeta','Transferencia','Nequi/Daviplata') NOT NULL,
  referencia      VARCHAR(50),
  registrado_por  INT NULL,
  CONSTRAINT fk_pago_factura FOREIGN KEY (id_factura)     REFERENCES facturas(id_factura),
  CONSTRAINT fk_pago_usuario FOREIGN KEY (registrado_por) REFERENCES usuarios(id_usuario) ON DELETE SET NULL
) ENGINE=InnoDB;

-- =====================================================
-- 6. AUDITORÍA
-- =====================================================

CREATE TABLE auditoria (
  id              BIGINT AUTO_INCREMENT PRIMARY KEY,
  id_usuario      INT NULL,
  accion          VARCHAR(50) NOT NULL,
  tabla_afectada  VARCHAR(60) NOT NULL,
  id_registro     INT NULL,
  detalle         JSON NULL,
  fecha           DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  ip              VARCHAR(45),
  KEY idx_aud_fecha (fecha),
  CONSTRAINT fk_aud_usuario FOREIGN KEY (id_usuario) REFERENCES usuarios(id_usuario) ON DELETE SET NULL
) ENGINE=InnoDB;

SET FOREIGN_KEY_CHECKS = 1;

-- =====================================================
-- VISTAS (para reportes y para calcular la edad)
-- =====================================================

CREATE OR REPLACE VIEW vista_pacientes AS
SELECT p.id_paciente,
       p.tipo_documento,
       p.numero_documento,
       CONCAT(p.nombres, ' ', p.apellidos) AS nombre_completo,
       TIMESTAMPDIFF(YEAR, p.fecha_nacimiento, CURDATE()) AS edad,
       p.telefono,
       p.email,
       p.estado,
       p.fecha_registro
FROM pacientes p;

CREATE OR REPLACE VIEW vista_citas AS
SELECT c.id_cita,
       c.fecha,
       c.hora_inicio,
       c.hora_fin,
       CONCAT(p.nombres, ' ', p.apellidos) AS paciente,
       t.nombre AS tratamiento,
       CONCAT(u.nombres, ' ', u.apellidos) AS profesional,
       c.estado
FROM citas c
JOIN pacientes p     ON p.id_paciente = c.id_paciente
JOIN tratamientos t  ON t.id_tratamiento = c.id_tratamiento
JOIN usuarios u      ON u.id_usuario = c.id_profesional;

CREATE OR REPLACE VIEW vista_ingresos_mensuales AS
SELECT DATE_FORMAT(fecha_pago, '%Y-%m') AS mes,
       metodo_pago,
       SUM(monto) AS total_recaudado
FROM pagos
GROUP BY DATE_FORMAT(fecha_pago, '%Y-%m'), metodo_pago;

-- =====================================================
-- DATOS INICIALES
-- =====================================================

INSERT INTO roles (nombre, descripcion) VALUES
('Administrador', 'Acceso total al sistema'),
('Recepción',     'Gestiona pacientes, citas y facturación'),
('Profesional',   'Atiende pacientes y registra tratamientos'),
('Contador',      'Consulta facturación y reportes de ingresos');

INSERT INTO permisos (modulo, accion) VALUES
('pacientes','ver'),('pacientes','crear'),('pacientes','editar'),('pacientes','eliminar'),
('citas','ver'),('citas','crear'),('citas','editar'),('citas','eliminar'),
('tratamientos','ver'),('tratamientos','crear'),('tratamientos','editar'),('tratamientos','eliminar'),
('facturacion','ver'),('facturacion','crear'),('facturacion','editar'),('facturacion','eliminar'),
('reportes','ver'),
('configuracion','ver'),('configuracion','editar');

-- Administrador: todos los permisos
INSERT INTO rol_permiso (id_rol, id_permiso)
SELECT 1, id_permiso FROM permisos;

-- Recepción: pacientes, citas y facturación (sin eliminar ni reportes)
INSERT INTO rol_permiso (id_rol, id_permiso)
SELECT 2, id_permiso FROM permisos
WHERE modulo IN ('pacientes','citas','facturacion') AND accion <> 'eliminar';

-- Profesional: ver pacientes y citas, gestionar tratamientos
INSERT INTO rol_permiso (id_rol, id_permiso)
SELECT 3, id_permiso FROM permisos
WHERE (modulo IN ('pacientes','citas') AND accion = 'ver')
   OR (modulo = 'tratamientos' AND accion IN ('ver','crear','editar'));

-- Contador: facturación (ver) y reportes
INSERT INTO rol_permiso (id_rol, id_permiso)
SELECT 4, id_permiso FROM permisos
WHERE (modulo = 'facturacion' AND accion = 'ver') OR modulo = 'reportes';

INSERT INTO categorias_tratamiento (nombre, descripcion) VALUES
('Facial',      'Tratamientos de rostro'),
('Corporal',    'Tratamientos corporales'),
('Láser',       'Procedimientos con láser'),
('Inyectables', 'Botox, rellenos y similares');

INSERT INTO tratamientos
  (id_categoria, nombre, descripcion, duracion_minutos, precio_base, numero_sesiones_recomendadas, requiere_consentimiento) VALUES
(1, 'Facial',             'Limpieza e hidratación facial', 60,  120000, 1, 0),
(4, 'Botox',              'Aplicación de toxina botulínica', 45, 650000, 1, 1),
(3, 'Depilación láser',   'Depilación láser por zona',      45, 180000, 6, 1);

-- =====================================================
-- USUARIO ADMINISTRADOR INICIAL
-- La contraseña NO se puede guardar en texto plano.
-- 1) Genera el hash con PHP:  echo password_hash('TuClaveSegura', PASSWORD_BCRYPT);
-- 2) Pega el resultado en lugar de PEGAR_HASH_AQUI y ejecuta este INSERT.
-- =====================================================
-- INSERT INTO usuarios (id_rol, nombres, apellidos, email, password_hash)
-- VALUES (1, 'Admin', 'BellaSoft', 'admin@bellasoft.com', 'PEGAR_HASH_AQUI');

-- =====================================================
-- ===== AGREGADO: lo que pide la entrega de la semana 3 =====
-- (DDL ya está arriba) -> restricciones, DML con datos de prueba,
-- UPDATE/DELETE, consultas (DQL) y transacción (TCL)
-- =====================================================

-- =====================================================
-- 7. RESTRICCIONES CHECK (reglas de negocio tomadas de script.js)
-- =====================================================
ALTER TABLE tratamientos
  ADD CONSTRAINT ck_trat_duracion CHECK (duracion_minutos >= 5),
  ADD CONSTRAINT ck_trat_precio   CHECK (precio_base >= 0),
  ADD CONSTRAINT ck_trat_sesiones CHECK (numero_sesiones_recomendadas >= 1);

ALTER TABLE citas
  ADD CONSTRAINT ck_cita_horas CHECK (hora_fin > hora_inicio);

ALTER TABLE facturas
  ADD CONSTRAINT ck_fac_montos CHECK (subtotal >= 0 AND descuento >= 0 AND impuesto >= 0
                                      AND descuento <= subtotal
                                      AND total = subtotal - descuento + impuesto);

ALTER TABLE factura_detalle
  ADD CONSTRAINT ck_det_cantidad CHECK (cantidad >= 1),
  ADD CONSTRAINT ck_det_subtotal CHECK (subtotal = cantidad * precio_unitario);

ALTER TABLE pagos
  ADD CONSTRAINT ck_pago_monto CHECK (monto > 0);

ALTER TABLE paciente_tratamiento
  ADD CONSTRAINT ck_pt_sesiones CHECK (sesiones_realizadas >= 0 AND sesiones_realizadas <= sesiones_totales);

-- =====================================================
-- 8. DML - DATOS DE PRUEBA (los mismos de las pantallas HTML / script.js)
-- Orden respetando las llaves foráneas.
-- Los hashes son de EJEMPLO (formato BCrypt); Spring Security generará los reales.
-- =====================================================

INSERT INTO usuarios (id_rol, nombres, apellidos, email, password_hash, telefono, activo, ultimo_acceso) VALUES
(1,'Laura', 'Rodríguez','laura@bellasoft.co',  '$2a$10$EJEMPLOhashLauraRodriguez000000000000000000000000000','3001110001',1,'2026-07-19 08:12:00'),
(2,'Camila','Torres',   'camila@bellasoft.co', '$2a$10$EJEMPLOhashCamilaTorres0000000000000000000000000000','3001110002',1,'2026-07-18 17:40:00'),
(3,'Andrés','Pérez',    'andres@bellasoft.co', '$2a$10$EJEMPLOhashAndresPerez00000000000000000000000000000','3001110003',0,'2026-07-12 10:00:00'),
(3,'Sofía', 'Gómez',    'sofia@bellasoft.co',  '$2a$10$EJEMPLOhashSofiaGomez000000000000000000000000000000','3001110004',1,'2026-07-18 15:10:00'),
(4,'Julián','Mora',     'julian@bellasoft.co', '$2a$10$EJEMPLOhashJulianMora000000000000000000000000000000','3001110005',1,'2026-07-15 09:30:00');

-- Peeling químico (inactivo), como en tratamientos.html. Los IDs 1-3 ya existen arriba.
INSERT INTO tratamientos
  (id_categoria, nombre, descripcion, duracion_minutos, precio_base, numero_sesiones_recomendadas, requiere_consentimiento, activo) VALUES
(1, 'Peeling químico', 'Renovación celular', 50, 240000, 3, 1, 0);

INSERT INTO pacientes (tipo_documento, numero_documento, nombres, apellidos, fecha_nacimiento, sexo, telefono, email, direccion, ciudad,
                       contacto_emergencia_nombre, contacto_emergencia_telefono, estado, acepta_tratamiento_datos, fecha_registro, created_by) VALUES
('CC','1002456','Ana',   'Ruiz',   '1995-03-14','Femenino', '3001234567','ana@gmail.com',      'Cra 10 # 20-30','Bogotá','Marta Ruiz',    '3009998877','Activo',  1,'2025-12-01 10:00:00',2),
('CC','1009876','Laura', 'Díaz',   '1990-08-02','Femenino', '3107654321','laura.d@gmail.com',  'Cll 45 # 12-08','Bogotá','Pedro Díaz',    '3008887766','Activo',  1,'2026-01-15 11:30:00',2),
('CC','1012456','María', 'López',  '1985-11-23','Femenino', '3156543210','maria.l@gmail.com',  'Av 68 # 5-50',  'Bogotá','Juan López',    '3007776655','Inactivo',1,'2026-02-10 09:15:00',2),
('CC','1020333','Miguel','Molina', '1988-05-30','Masculino','3012223344','miguel.m@gmail.com', 'Cll 100 # 15-20','Bogotá','Rosa Molina',  '3006665544','Activo',  1,'2026-03-05 14:00:00',2),
('CC','1030444','Lola',  'Lolita', '1999-01-09','Femenino', '3023334455','lola.l@gmail.com',   'Cra 7 # 72-10', 'Bogotá','Carlos Lolita', '3005554433','Activo',  1,'2026-04-20 16:45:00',2);

INSERT INTO historia_clinica (id_paciente, alergias, enfermedades_previas, medicamentos_actuales, cirugias_previas, embarazo_lactancia, tipo_piel) VALUES
(1,'Ninguna conocida',NULL,          NULL,           NULL,                 0,'Mixta'),
(2,'Látex',           'Hipertensión','Losartán 50mg',NULL,                 0,'Seca'),
(3,NULL,              NULL,          NULL,           'Rinoplastia (2018)', 0,'Grasa'),
(4,'Penicilina',      NULL,          NULL,           NULL,                 0,'Normal'),
(5,NULL,              NULL,          NULL,           NULL,                 0,'Sensible');

-- Profesional: Sofía Gómez (id_usuario = 4). Citas del 19/07/2026 como en script.js (+1 ya atendida)
INSERT INTO citas (id_paciente, id_tratamiento, id_profesional, fecha, hora_inicio, hora_fin, estado, created_by) VALUES
(2,1,4,'2026-07-19','09:00','10:00','Confirmada',2),
(4,2,4,'2026-07-19','10:30','11:15','Programada',2),
(5,3,4,'2026-07-19','11:45','12:30','Programada',2),
(1,3,4,'2026-07-15','09:00','09:45','Atendida',  2);

INSERT INTO paciente_tratamiento (id_paciente, id_tratamiento, id_profesional, fecha_inicio, sesiones_totales, sesiones_realizadas, estado, notas) VALUES
(1,3,4,'2026-07-15',6,1,'En curso','Depilación de piernas completas'),
(5,3,4,'2026-07-19',6,0,'En curso',NULL);

INSERT INTO consentimientos (id_paciente, id_tratamiento, fecha_firma, archivo_url) VALUES
(1,3,'2026-07-15 08:50:00','/consentimientos/ana_ruiz_laser.pdf'),
(4,2,'2026-07-17 10:00:00','/consentimientos/miguel_molina_botox.pdf');

INSERT INTO sesiones_tratamiento (id_paciente_tratamiento, id_cita, fecha, productos_utilizados, zona_tratada, observaciones) VALUES
(1,4,'2026-07-15 09:00:00','Gel conductor','Piernas','Sin reacciones adversas');

-- Facturas F-0001..F-0003 como en facturacion.html (+ F-0004 con pago parcial)
INSERT INTO facturas (numero_factura, id_paciente, fecha_emision, subtotal, descuento, impuesto, total, estado_pago, created_by) VALUES
('F-0001',1,'2026-07-15 10:00:00',180000,0,0,180000,'Anulada',  2),
('F-0002',4,'2026-07-17 11:00:00',650000,0,0,650000,'Pendiente',2),
('F-0003',2,'2026-07-18 12:00:00',120000,0,0,120000,'Pagada',   2),
('F-0004',5,'2026-07-19 13:00:00',180000,0,0,180000,'Parcial',  2);

INSERT INTO factura_detalle (id_factura, id_tratamiento, descripcion, cantidad, precio_unitario, subtotal) VALUES
(1,3,'Depilación láser',1,180000,180000),
(2,2,'Botox',           1,650000,650000),
(3,1,'Facial',          1,120000,120000),
(4,3,'Depilación láser',1,180000,180000);

INSERT INTO pagos (id_factura, fecha_pago, monto, metodo_pago, referencia, registrado_por) VALUES
(3,'2026-07-18 12:05:00',120000,'Tarjeta',       'VOUCHER-8841',2),
(4,'2026-07-19 13:10:00', 80000,'Nequi/Daviplata','NEQ-20260719',2);

INSERT INTO auditoria (id_usuario, accion, tabla_afectada, id_registro, detalle, ip) VALUES
(2,'CREAR','facturas',3,JSON_OBJECT('numero','F-0003','total',120000),'192.168.1.10');

-- =====================================================
-- 9. DML - ACTUALIZACIÓN Y ELIMINACIÓN (con condición)
-- =====================================================

-- La cita de Laura ya fue atendida
UPDATE citas SET estado = 'Atendida' WHERE id_cita = 1;

-- Subir 5% el precio base del Facial (el precio_unitario de facturas viejas NO cambia)
UPDATE tratamientos SET precio_base = precio_base * 1.05 WHERE nombre = 'Facial';

-- Desactivar un usuario (borrado lógico: no se pierde el historial)
UPDATE usuarios SET activo = 0 WHERE email = 'andres@bellasoft.co';

-- Cancelar una cita con motivo
UPDATE citas SET estado = 'Cancelada', motivo_cancelacion = 'Paciente no puede asistir' WHERE id_cita = 3;

-- Eliminar un registro de prueba (cita cancelada creada solo para este ejemplo)
INSERT INTO citas (id_paciente, id_tratamiento, id_profesional, fecha, hora_inicio, hora_fin, estado)
VALUES (3,1,4,'2026-07-20','14:00','15:00','Cancelada');
DELETE FROM citas WHERE estado = 'Cancelada' AND fecha = '2026-07-20';

-- =====================================================
-- 10. DQL - CONSULTAS DE EJEMPLO (pantallas del sistema)
-- =====================================================

-- Citas del día (pantalla Citas)
SELECT * FROM vista_citas WHERE fecha = '2026-07-19' ORDER BY hora_inicio;

-- Pacientes con edad calculada (pantalla Pacientes)
SELECT nombre_completo, edad, telefono, estado FROM vista_pacientes;

-- Facturas con total pagado y saldo pendiente (pantalla Facturación)
SELECT f.numero_factura, DATE(f.fecha_emision) AS fecha,
       CONCAT(p.nombres,' ',p.apellidos) AS paciente,
       f.total, COALESCE(SUM(pg.monto),0) AS pagado,
       f.total - COALESCE(SUM(pg.monto),0) AS saldo, f.estado_pago
FROM facturas f
JOIN pacientes p       ON p.id_paciente = f.id_paciente
LEFT JOIN pagos pg     ON pg.id_factura = f.id_factura
GROUP BY f.id_factura, p.nombres, p.apellidos
ORDER BY f.numero_factura DESC;

-- Reportes: ingresos por tratamiento (excluye facturas anuladas)
SELECT t.nombre AS tratamiento, SUM(d.subtotal) AS ingresos
FROM factura_detalle d
JOIN facturas f     ON f.id_factura = d.id_factura
JOIN tratamientos t ON t.id_tratamiento = d.id_tratamiento
WHERE f.estado_pago <> 'Anulada'
GROUP BY t.nombre
ORDER BY ingresos DESC;

-- Reportes: citas por estado
SELECT estado, COUNT(*) AS total FROM citas GROUP BY estado;

-- Reportes: ingresos recaudados por mes y método
SELECT * FROM vista_ingresos_mensuales;

-- Permisos de un rol (pantalla Configuración)
SELECT r.nombre AS rol, p.modulo, p.accion
FROM rol_permiso rp
JOIN roles r    ON r.id_rol = rp.id_rol
JOIN permisos p ON p.id_permiso = rp.id_permiso
WHERE r.nombre = 'Recepción'
ORDER BY p.modulo, p.accion;

-- =====================================================
-- 11. TCL - TRANSACCIÓN: emitir factura + registrar pago (todo o nada)
-- =====================================================
START TRANSACTION;

  INSERT INTO facturas (numero_factura, id_paciente, fecha_emision, subtotal, descuento, impuesto, total, estado_pago, created_by)
  VALUES ('F-0005', 2, '2026-07-20 09:00:00', 360000, 36000, 0, 324000, 'Pagada', 2);

  SET @id_nueva = LAST_INSERT_ID();

  INSERT INTO factura_detalle (id_factura, id_tratamiento, descripcion, cantidad, precio_unitario, subtotal)
  VALUES (@id_nueva, 3, 'Depilación láser', 2, 180000, 360000);

  INSERT INTO pagos (id_factura, monto, metodo_pago, referencia, registrado_por)
  VALUES (@id_nueva, 324000, 'Transferencia', 'TRF-0005', 2);

COMMIT;   -- si algo falla antes: ROLLBACK;
