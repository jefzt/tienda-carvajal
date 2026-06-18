# Wishlist Carvajal - Prueba Técnica

Aplicación web para la funcionalidad **Lista de Deseos** del modelo E-commerce B2C de Carvajal. Permite a los clientes ver el catálogo de productos, agregar productos a su lista de deseos, gestionarla y consultar el histórico de movimientos realizados.

---

## Tabla de contenido

1. [Tecnologías](#tecnologías)
2. [Estructura del proyecto](#estructura-del-proyecto)
3. [Requisitos previos](#requisitos-previos)
4. [Base de datos](#base-de-datos)
5. [Despliegue del backend](#despliegue-del-backend)
6. [Despliegue del frontend](#despliegue-del-frontend)
7. [Endpoints API](#endpoints-api)
8. [Modelo de base de datos](#modelo-de-base-de-datos)
9. [Pruebas](#pruebas)
10. [Notas de la sustentación](#notas-de-la-sustentación)

---

## Tecnologías

| Capa | Tecnología | Versión |
|---|---|---|
| Backend | Java | 21 |
| Backend | Spring Boot | 3.4.0 |
| Backend | Spring Data JPA + Hibernate | 6.x |
| Backend | Lombok | última |
| Backend | Maven | 3.x |
| Base de datos | MySQL | 8.x |
| Frontend | Angular | 19 |
| Frontend | TypeScript | 5.x |
| Frontend | Node.js | 18+ |

---

## Estructura del proyecto

```
Wishlist/
├── wishlist/                    Backend (Spring Boot)
│   ├── pom.xml
│   └── src/
│       ├── main/
│       │   ├── java/com/carvajal/wishlist/
│       │   │   ├── controller/       Controladores REST
│       │   │   ├── service/          Lógica de negocio
│       │   │   ├── repository/       Repositorios JPA
│       │   │   ├── entity/           Entidades JPA
│       │   │   ├── dto/              Objetos de transferencia
│       │   │   └── WishlistApplication.java
│       │   └── resources/
│       │       └── application.properties
│       └── test/                Pruebas unitarias e integración
│
└── Wishlist_Front/              Frontend (Angular)
    └── src/app/
        ├── components/navbar/   Componente de navegación
        ├── pages/
        │   ├── catalog/         Vista del catálogo
        │   ├── wishlist/        Vista lista de deseos
        │   └── movements/       Vista histórico
        ├── services/            Servicios HTTP
        ├── models/              Interfaces TypeScript
        ├── app.module.ts
        └── app-routing.module.ts
```

---

## Requisitos previos

Antes de desplegar el proyecto, debe tener instalado en su máquina:

- **Java JDK 21** o superior
- **Maven 3.x** (o usar el wrapper `mvnw` incluido)
- **MySQL Server 8.x** corriendo en `localhost:3306`
- **MySQL Workbench** (opcional, para administrar la BD)
- **Node.js 18+** y **npm**
- **Angular CLI**: si no lo tiene, instálelo con:
  ```bash
  npm install -g @angular/cli
  ```

---

## Base de datos

### 1. Crear la base de datos y cargar datos iniciales

1. Abra **MySQL Workbench** y conéctese a su servidor MySQL local.
2. Abra el archivo `wishlist_mysql.sql` (incluido en este repositorio).
3. Ejecútelo completo (`Ctrl + Shift + Enter`).

El script crea la base `wishlist`, las 4 tablas necesarias y carga 2 clientes + 8 productos de prueba (uno con stock 0 para validar la alerta de productos agotados).

### 2. Credenciales por defecto

| Campo | Valor |
|---|---|
| Host | `localhost` |
| Puerto | `3306` |
| Base de datos | `wishlist` |
| Usuario | `root` |
| Password | _(el que tenga configurado en su MySQL)_ |

Estas credenciales deben coincidir con las del archivo `application.properties` del backend. Editar si es necesario.

---

## Despliegue del backend

### 1. Configurar credenciales de MySQL

Abrir `wishlist/src/main/resources/application.properties` y verificar que las credenciales del usuario y password coincidan con su MySQL local:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/wishlist?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
spring.datasource.username=root
spring.datasource.password=SU_PASSWORD_AQUI
```

### 2. Compilar y ejecutar

Desde la carpeta `wishlist/`:

```bash
mvn clean install -DskipTests
mvn spring-boot:run
```

El backend arrancará en `http://localhost:8080`.

### 3. Verificar que el backend está arriba

Abra en el navegador:

```
http://localhost:8080/productos/catalogo
```

Debe devolver un JSON con 8 productos. Si responde, el backend está OK.

---

## Despliegue del frontend

Desde la carpeta `Wishlist_Front/`:

```bash
npm install
ng serve
```

El frontend arrancará en `http://localhost:4200`.

Abra en el navegador `http://localhost:4200` y debe ver la aplicación con:

- **Catálogo**: lista de productos
- **Lista de deseos**: productos guardados (vacía al inicio)
- **Historial de movimientos**: acciones realizadas

---

## Endpoints API

El backend expone los siguientes endpoints REST:

### Productos

| Método | URL | Descripción |
|---|---|---|
| `GET` | `/productos/catalogo` | Lista los productos disponibles con su stock |

### Lista de deseos

| Método | URL | Descripción |
|---|---|---|
| `GET` | `/deseos/{idCliente}` | Lista los deseos del cliente (con alertas de stock si aplica) |
| `POST` | `/deseos/agregar` | Agrega un producto a la lista de deseos |
| `PUT` | `/deseos/actualizar/{idDeseo}` | Modifica unidades o nota de un deseo |
| `DELETE` | `/deseos/eliminar/{idDeseo}` | Elimina un deseo de la lista |
| `GET` | `/deseos/movimientos/{idCliente}` | Histórico de movimientos del cliente |

### Ejemplo de payload para agregar a deseos

```json
POST /deseos/agregar
Content-Type: application/json

{
  "idCliente": 1,
  "idProducto": 1,
  "unidades": 2,
  "nota": "Para regalo de cumpleaños"
}
```

---

## Modelo de base de datos

El modelo de datos consta de 4 tablas relacionadas. El detalle completo del esquema (incluyendo diagrama y descripción de cada tabla) se encuentra en el archivo [`MODELO_BD.md`](./MODELO_BD.md).

Resumen rápido:

- **clientes**: información de los clientes registrados.
- **productos**: catálogo de productos disponibles para la venta.
- **deseos_productos**: productos que el cliente quiere comprar a futuro.
- **registro_movimientos**: histórico de todas las acciones (AGREGADO, ACTUALIZADO, ELIMINADO).

---

## Pruebas

El proyecto incluye pruebas unitarias y de integración en `wishlist/src/test/java/`:

- **`DeseoServicioTest`**: pruebas unitarias de la lógica de negocio (agregar, modificar, eliminar, alerta de stock) usando Mockito.
- **`ProductoServicioTest`**: prueba unitaria del catálogo, validando el cálculo del campo `disponible`.
- **`DeseoControladorTest`**: prueba de integración del controlador con MockMvc.

Para ejecutar las pruebas:

```bash
mvn test
```

---

## Notas de la sustentación

### Decisiones técnicas

- **Base de datos relacional (MySQL)**: se eligió por la naturaleza estructurada del modelo (clientes, productos, deseos, movimientos) y las relaciones uno-a-muchos entre cliente-deseos y producto-deseos.
- **ORM JPA/Hibernate**: cumple con el requisito de capa de persistencia mediante ORM.
- **Autenticación simulada**: la prueba indica que se asume al usuario autenticado. En el frontend, se utiliza un `idCliente = 1` fijo. En producción, este valor vendría del token JWT del usuario autenticado.
- **CORS habilitado en `*`**: para que el frontend en `:4200` pueda llamar al backend en `:8080` durante el desarrollo.

### Requisitos funcionales cumplidos

- [x] El cliente ve el catálogo de productos con su stock.
- [x] El cliente puede listar, agregar, eliminar y actualizar productos de su lista de deseos.
- [x] Notificación cuando un producto deseado no está en stock (agotado o sin unidades suficientes).
- [x] Histórico de registros (AGREGADO, ACTUALIZADO, ELIMINADO).

### Requisitos técnicos cumplidos

- [x] Java + Spring Boot + Angular.
- [x] Lógica vía API REST.
- [x] Persistencia con ORM (JPA / Hibernate).
- [x] Pruebas unitarias y de integración.
- [x] Documento con modelo de base de datos (`MODELO_BD.md`).
- [x] README con manual de despliegue.
- [x] Script de creación y datos iniciales (`wishlist_mysql.sql`).
