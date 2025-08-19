-- Script de creación de base de datos ShopLite para PostgreSQL
-- Ejecutar este script en PostgreSQL para crear las tablas necesarias

-- Crear base de datos (ejecutar por separado si es necesario)
-- CREATE DATABASE shoplite;

-- Usar la base de datos
-- \c shoplite;

-- Eliminar tablas si existen (para recrear)
DROP TABLE IF EXISTS products CASCADE;
DROP TABLE IF EXISTS users CASCADE;

-- Crear tabla de usuarios
CREATE TABLE users (
    id SERIAL PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL CHECK (role IN ('USER', 'ADMIN')),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Crear tabla de productos
CREATE TABLE products (
    id SERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    price DECIMAL(10,2) NOT NULL CHECK (price >= 0),
    description TEXT,
    stock INTEGER DEFAULT 0 CHECK (stock >= 0),
    category VARCHAR(100),
    image_url VARCHAR(500),
    active BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Índices para mejorar rendimiento
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_role ON users(role);
CREATE INDEX idx_products_name ON products(name);
CREATE INDEX idx_products_category ON products(category);
CREATE INDEX idx_products_active ON products(active);

-- Insertar datos de ejemplo para usuarios
INSERT INTO users (email, password, role) VALUES 
('admin@shoplite.com', 'admin123', 'ADMIN'),
('user@shoplite.com', 'user123', 'USER'),
('juan.perez@email.com', 'password123', 'USER'),
('maria.garcia@email.com', 'mypass456', 'USER'),
('carlos.lopez@email.com', 'secure789', 'USER');

-- Insertar datos de ejemplo para productos
INSERT INTO products (name, price, description, stock, category, image_url) VALUES 
('Laptop HP Pavilion', 899.99, 'Laptop HP Pavilion 15.6" Intel Core i5, 8GB RAM, 256GB SSD', 15, 'Electrónicos', 'https://example.com/laptop-hp.jpg'),
('Smartphone Samsung Galaxy', 699.99, 'Samsung Galaxy S23 128GB, Cámara 50MP, Pantalla 6.1"', 25, 'Electrónicos', 'https://example.com/samsung-galaxy.jpg'),
('Auriculares Sony WH-1000XM4', 299.99, 'Auriculares inalámbricos con cancelación de ruido', 30, 'Audio', 'https://example.com/sony-headphones.jpg'),
('Teclado Mecánico Logitech', 129.99, 'Teclado mecánico gaming RGB con switches Cherry MX', 20, 'Accesorios', 'https://example.com/logitech-keyboard.jpg'),
('Monitor LG UltraWide', 449.99, 'Monitor LG 29" UltraWide 2560x1080 IPS', 12, 'Monitores', 'https://example.com/lg-monitor.jpg'),
('Mouse Gaming Razer', 79.99, 'Mouse gaming Razer DeathAdder V3 con sensor 30K DPI', 35, 'Accesorios', 'https://example.com/razer-mouse.jpg'),
('Tablet iPad Air', 599.99, 'iPad Air 10.9" 64GB WiFi con chip M1', 18, 'Tablets', 'https://example.com/ipad-air.jpg'),
('Cámara Canon EOS', 1299.99, 'Cámara DSLR Canon EOS 90D con lente 18-55mm', 8, 'Fotografía', 'https://example.com/canon-camera.jpg'),
('Impresora HP LaserJet', 199.99, 'Impresora láser HP LaserJet Pro M404n monocromática', 22, 'Oficina', 'https://example.com/hp-printer.jpg'),
('Disco Duro Externo', 89.99, 'Disco duro externo Seagate 2TB USB 3.0 portátil', 40, 'Almacenamiento', 'https://example.com/seagate-hdd.jpg');

-- Función para actualizar timestamp de updated_at automáticamente
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

-- Triggers para actualizar updated_at automáticamente
CREATE TRIGGER update_users_updated_at BEFORE UPDATE ON users 
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_products_updated_at BEFORE UPDATE ON products 
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- Verificar que los datos se insertaron correctamente
SELECT 'Usuarios creados:' as info, COUNT(*) as total FROM users;
SELECT 'Productos creados:' as info, COUNT(*) as total FROM products;

-- Mostrar algunos datos de ejemplo
SELECT 'Usuarios de ejemplo:' as info;
SELECT id, email, role, created_at FROM users LIMIT 3;

SELECT 'Productos de ejemplo:' as info;
SELECT id, name, price, category, stock FROM products LIMIT 5;
