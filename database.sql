CREATE DATABASE IF NOT EXISTS mercadolibre_db
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE mercadolibre_db;

CREATE TABLE IF NOT EXISTS usuarios (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password_md5 CHAR(32) NOT NULL,
    rol ENUM('admin','cliente') NOT NULL DEFAULT 'cliente'
);

CREATE TABLE IF NOT EXISTS categorias (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL
);

CREATE TABLE IF NOT EXISTS productos (
    id INT AUTO_INCREMENT PRIMARY KEY,
    categoria_id INT NOT NULL,
    nombre VARCHAR(150) NOT NULL,
    descripcion TEXT,
    precio DECIMAL(10,2) NOT NULL,
    stock INT NOT NULL DEFAULT 0,
    imagen VARCHAR(255),
    CONSTRAINT fk_producto_categoria FOREIGN KEY (categoria_id)
        REFERENCES categorias(id)
);

CREATE TABLE IF NOT EXISTS pedidos (
    id INT AUTO_INCREMENT PRIMARY KEY,
    usuario_id INT NOT NULL,
    estado VARCHAR(30) NOT NULL DEFAULT 'pendiente',
    total DECIMAL(10,2) NOT NULL DEFAULT 0,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_pedido_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios(id)
);

CREATE TABLE IF NOT EXISTS pedido_items (
    id INT AUTO_INCREMENT PRIMARY KEY,
    pedido_id INT NOT NULL,
    producto_id INT NOT NULL,
    cantidad INT NOT NULL,
    precio_unitario DECIMAL(10,2) NOT NULL,
    CONSTRAINT fk_item_pedido FOREIGN KEY (pedido_id) REFERENCES pedidos(id) ON DELETE CASCADE,
    CONSTRAINT fk_item_producto FOREIGN KEY (producto_id) REFERENCES productos(id)
);

INSERT IGNORE INTO categorias(id,nombre) VALUES
    (1,'Cocina'), (2,'Hogar'), (3,'Accesorios');

INSERT IGNORE INTO usuarios(id,nombre,email,password_md5,rol) VALUES
    (1,'Administrador','admin@mercadolibre.test','0192023a7bbd73250516f069df18b500','admin'),
    (2,'Cliente Demo','cliente@mercadolibre.test','e10adc3949ba59abbe56e057f20f883e','cliente');

INSERT IGNORE INTO productos(id,categoria_id,nombre,descripcion,precio,stock,imagen) VALUES
    (1,1,'Delantal de cocina orangután','Delantal lavable con estampado de orangután.',199.00,20,'assets/img/delantal-orangutan.webp'),
    (2,1,'Delantal impermeable','Delantal impermeable con tirantes ajustables.',249.00,15,'assets/img/delantal-orangutan.webp'),
    (3,2,'Delantal para parrilla','Delantal resistente para parrilladas.',279.00,12,'assets/img/delantal-orangutan.webp');

CREATE USER IF NOT EXISTS 'javauser'@'localhost' IDENTIFIED BY 'Cambiar-123!';
GRANT SELECT, INSERT, UPDATE, DELETE ON mercadolibre_db.* TO 'javauser'@'localhost';
