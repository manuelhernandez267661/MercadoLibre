# MercadoLibre — Proyecto Final (Aplicaciones Web)

Aplicación web de comercio electrónico desarrollada con **Java (Jakarta EE 11)** sobre **Apache Tomcat** y **MySQL**, integrando dos clientes que comparten la misma base de datos y capa DAO/JavaBeans:

1. **Módulo de administración clásico:** Servlets, JSP, JSTL, EL, fragmentos `.jspf`, filtros de sesión/rol y carga de imágenes.
2. **Portal público moderno (desacoplado):** HTML5 semántico, CSS3 *mobile-first* (Grid + Flexbox) y JavaScript puro (`fetch`, `async/await`, DOM, BOM y JWT).

---

## Requisitos previos

- **JDK 17+**
- **Apache Tomcat 10.1 / 11** (Jakarta EE)
- **MySQL 8+** (o MariaDB compatible)
- **Maven 3.9+** (o Apache NetBeans 24+)

---

## Instalación y ejecución

### 1. Base de datos MySQL

Ejecuta el script `database.sql` en tu servidor MySQL:

```sql
SOURCE database.sql;
```

Esto crea la base de datos `mercadolibre_db`, las tablas (`usuarios`, `categorias`, `productos`, `pedidos`, `pedido_items`), datos iniciales de prueba y el usuario `javauser@localhost`.

### 2. Configuración fuera del código

La conexión a MySQL y la clave JWT se configuran fuera del código fuente en `src/main/webapp/META-INF/context.xml` (JNDI `jdbc/mercadolibre` y `jwtSecret`) o mediante variables de entorno del sistema:

- `DB_URL` (ej. `jdbc:mysql://localhost:3306/mercadolibre_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC`)
- `DB_USER` (ej. `javauser`)
- `DB_PASSWORD` (ej. `Cambiar-123!`)
- `JWT_SECRET` (cadena de al menos 32 caracteres)

### 3. Compilar y desplegar

Con Maven:

```bash
mvn clean package
```

Despliega el archivo generado `target/MercadoLibre-1.0-SNAPSHOT.war` en Tomcat o ejecútalo directamente desde **NetBeans** (*Run*).

---

## Cuentas de prueba (`database.sql`)

| Rol | Correo | Contraseña | Acceso |
| --- | --- | --- | --- |
| `admin` | `admin@mercadolibre.test` | `admin123` | `/login.jsp` → `/admin/products` |
| `cliente` | `cliente@mercadolibre.test` | `123456` | `/login.html` → `/index.html` |

---

## Endpoints de la API REST (`/api/*`)

| Método | Ruta | Descripción | Autenticación | Códigos |
| --- | --- | --- | --- | --- |
| `GET` | `/api/products` | Lista productos (admite `?search=` y `?categoryId=`) | Pública | `200`, `400`, `500` |
| `GET` | `/api/products/{id}` | Obtiene un producto por ID | Pública | `200`, `400`, `404` |
| `GET` | `/api/categories` | Lista categorías disponibles | Pública | `200`, `500` |
| `POST` | `/api/auth/login` | Inicia sesión y devuelve token JWT | Pública | `200`, `400`, `401` |
| `POST` | `/api/auth/register` | Registra un usuario con rol `cliente` y devuelve JWT | Pública | `201`, `400` |
| `GET` | `/api/orders` | Lista los pedidos del usuario (o todos si es `admin`) | JWT (`Bearer`) | `200`, `401` |
| `POST` | `/api/orders` | Crea un pedido transaccional y descuenta stock | JWT (`cliente`) | `201`, `400`, `401`, `403` |
| `PUT` | `/api/products/{id}` | Actualiza un producto | JWT (`admin`) | `200`, `400`, `401`, `403`, `404` |
| `DELETE` | `/api/products/{id}` | Elimina un producto | JWT (`admin`) | `200`, `401`, `403`, `404` |
