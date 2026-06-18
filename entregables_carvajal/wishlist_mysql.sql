-- ============================================================
-- SCRIPT DE CREACION - WISHLIST CARVAJAL
-- Motor: MySQL 8.x
-- ============================================================

DROP DATABASE IF EXISTS wishlist;
CREATE DATABASE wishlist;
USE wishlist;

-- ============================================================
-- TABLA: clientes
-- ============================================================
CREATE TABLE clientes (
    id_cliente       BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre_completo  VARCHAR(150)   NOT NULL,
    correo           VARCHAR(150)   NOT NULL,
    telefono         VARCHAR(20),
    fecha_registro   DATETIME       NOT NULL
);

-- ============================================================
-- TABLA: productos
-- ============================================================
CREATE TABLE productos (
    id_producto          BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre               VARCHAR(150)   NOT NULL,
    descripcion          VARCHAR(500),
    precio               DECIMAL(15,2)  NOT NULL,
    cantidad_disponible  INT            NOT NULL DEFAULT 0,
    marca                VARCHAR(100),
    categoria            VARCHAR(100),
    activo               BOOLEAN        NOT NULL DEFAULT TRUE,
    fecha_registro       DATETIME       NOT NULL
);

-- ============================================================
-- TABLA: deseos_productos
-- ============================================================
CREATE TABLE deseos_productos (
    id_deseo        BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_cliente      BIGINT     NOT NULL,
    id_producto     BIGINT     NOT NULL,
    unidades        INT        NOT NULL,
    fecha_agregado  DATETIME   NOT NULL,
    nota            VARCHAR(255),
    FOREIGN KEY (id_cliente)  REFERENCES clientes(id_cliente),
    FOREIGN KEY (id_producto) REFERENCES productos(id_producto)
);

-- ============================================================
-- TABLA: registro_movimientos
-- ============================================================
CREATE TABLE registro_movimientos (
    id_movimiento     BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_cliente        BIGINT      NOT NULL,
    id_producto       BIGINT      NOT NULL,
    unidades          INT         NOT NULL,
    tipo_movimiento   VARCHAR(20) NOT NULL,
    nota              VARCHAR(255),
    fecha_movimiento  DATETIME    NOT NULL,
    FOREIGN KEY (id_cliente)  REFERENCES clientes(id_cliente),
    FOREIGN KEY (id_producto) REFERENCES productos(id_producto)
);

-- ============================================================
-- DATOS INICIALES
-- ============================================================

INSERT INTO clientes (nombre_completo, correo, telefono, fecha_registro) VALUES
('Carlos Ramirez', 'carlos@email.com', '3001234567', NOW()),
('Laura Gomez',    'laura@email.com',  '3109876543', NOW());

INSERT INTO productos (nombre, descripcion, precio, cantidad_disponible, marca, categoria, activo, fecha_registro) VALUES
('Smartphone Galaxy A55',  'Pantalla AMOLED 128GB RAM 8GB',                           1299000, 15, 'Samsung',  'Tecnologia',     TRUE, NOW()),
('Audifonos Bluetooth',    'Audifonos inalambricos con cancelacion de ruido',          350000, 25, 'Sony',     'Tecnologia',     TRUE, NOW()),
('Smartwatch Pro',         'Reloj inteligente con GPS y monitor de ritmo cardiaco',    580000, 10, 'Xiaomi',   'Tecnologia',     TRUE, NOW()),
('Tablet de 10 pulgadas',  'Tablet HD con 64GB de almacenamiento',                     890000,  8, 'Lenovo',   'Tecnologia',     TRUE, NOW()),
('Teclado Mecanico',       'Teclado gamer RGB switches azules',                        280000, 20, 'Redragon', 'Accesorios',     TRUE, NOW()),
('Mouse Inalambrico',      'Mouse ergonomico 2400 DPI',                                150000, 30, 'Logitech', 'Accesorios',     TRUE, NOW()),
('Camara Web HD',          'Camara web 1080p con microfono integrado',                 220000,  0, 'Logitech', 'Accesorios',     TRUE, NOW()),
('Disco Duro 1TB',         'Disco duro externo USB 3.0',                               320000, 12, 'WD',       'Almacenamiento', TRUE, NOW());

-- ============================================================
-- VERIFICACION
-- ============================================================
SELECT 'Clientes:'  AS info, COUNT(*) AS total FROM clientes;
SELECT 'Productos:' AS info, COUNT(*) AS total FROM productos;
