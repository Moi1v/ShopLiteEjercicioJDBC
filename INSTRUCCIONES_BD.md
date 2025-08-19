# Instrucciones para configurar la Base de Datos PostgreSQL - ShopLite

## Requisitos previos
- PostgreSQL instalado y ejecutándose en el puerto 5433
- Usuario: `postgres`
- Contraseña: `admin123`

## Pasos para configurar la base de datos

### 1. Conectar a PostgreSQL
```bash
psql -h localhost -p 5433 -U postgres
```

### 2. Crear la base de datos (opcional)
Si deseas crear una base de datos específica para ShopLite:
```sql
CREATE DATABASE shoplite;
\c shoplite;
```

### 3. Ejecutar el script SQL
Desde la línea de comandos de PostgreSQL:
```bash
\i src/main/resources/shoplite_database.sql
```

O desde la línea de comandos del sistema:
```bash
psql -h localhost -p 5433 -U postgres -f src/main/resources/shoplite_database.sql
```

## Verificación de la instalación

Después de ejecutar el script, deberías ver:
- 2 tablas creadas: `users` y `products`
- 5 usuarios de ejemplo insertados
- 10 productos de ejemplo insertados

### Consultas de verificación
```sql
-- Ver usuarios creados
SELECT id, email, role FROM users;

-- Ver productos creados
SELECT id, name, price, category FROM products LIMIT 5;

-- Verificar estructura de tablas
\d users
\d products
```

## Configuración actual del proyecto

### Conexión de base de datos
- **Host:** localhost
- **Puerto:** 5433
- **Base de datos:** postgres
- **Usuario:** postgres
- **Contraseña:** admin123

### Dependencias agregadas al pom.xml
- PostgreSQL JDBC Driver (42.7.3)
- JSTL para JSP (3.0.1)
- Jakarta Servlet API (6.0.0)

### Archivos modificados
1. `pom.xml` - Dependencias PostgreSQL y JSTL
2. `connexiondb.java` - Mejorada gestión de conexiones
3. `persistence.xml` - Configuración JPA para PostgreSQL
4. `shoplite_database.sql` - Script de creación de tablas y datos

## Usuarios de prueba disponibles
- **Admin:** admin@shoplite.com / admin123
- **Usuario:** user@shoplite.com / user123
- **Otros usuarios:** juan.perez@email.com, maria.garcia@email.com, carlos.lopez@email.com

## Notas importantes
- Las tablas incluyen campos adicionales como `created_at`, `updated_at`, `stock`, `description`, etc.
- Se han creado índices para mejorar el rendimiento
- Los triggers actualizan automáticamente el campo `updated_at`
- La configuración mantiene la arquitectura por capas (controllers → services → repositories)
