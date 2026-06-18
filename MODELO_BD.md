# Modelo de Base de Datos - Wishlist Carvajal

Motor: **MySQL 8.x**
Base de datos: **`wishlist`**

---

## Diagrama Entidad-Relación

```mermaid
erDiagram
    CLIENTES ||--o{ DESEOS_PRODUCTOS : "tiene"
    CLIENTES ||--o{ REGISTRO_MOVIMIENTOS : "realiza"
    PRODUCTOS ||--o{ DESEOS_PRODUCTOS : "está en"
    PRODUCTOS ||--o{ REGISTRO_MOVIMIENTOS : "es afectado en"

    CLIENTES {
        BIGINT id_cliente PK
        VARCHAR nombre_completo
        VARCHAR correo
        VARCHAR telefono
        DATETIME fecha_registro
    }

    PRODUCTOS {
        BIGINT id_producto PK
        VARCHAR nombre
        VARCHAR descripcion
        DECIMAL precio
        INT cantidad_disponible
        VARCHAR marca
        VARCHAR categoria
        BOOLEAN activo
        DATETIME fecha_registro
    }

    DESEOS_PRODUCTOS {
        BIGINT id_deseo PK
        BIGINT id_cliente FK
        BIGINT id_producto FK
        INT unidades
        DATETIME fecha_agregado
        VARCHAR nota
    }

    REGISTRO_MOVIMIENTOS {
        BIGINT id_movimiento PK
        BIGINT id_cliente FK
        BIGINT id_producto FK
        INT unidades
        VARCHAR tipo_movimiento
        VARCHAR nota
        DATETIME fecha_movimiento
    }
```

---

## Descripción de tablas

### `clientes`

Almacena los datos básicos de los clientes registrados en la plataforma. Para la prueba se asume que el usuario ya está autenticado (`idCliente = 1`).

| Columna | Tipo | Nulo | Descripción |
|---|---|---|---|
| `id_cliente` | BIGINT (PK, AUTO_INCREMENT) | No | Identificador único del cliente |
| `nombre_completo` | VARCHAR(150) | No | Nombre y apellidos del cliente |
| `correo` | VARCHAR(150) | No | Correo electrónico |
| `telefono` | VARCHAR(20) | Sí | Número de teléfono |
| `fecha_registro` | DATETIME | No | Fecha en que se registró el cliente |

---

### `productos`

Catálogo de productos ofrecidos por Carvajal. Cada producto tiene una cantidad disponible (stock) que se valida al momento de mostrar las listas de deseos.

| Columna | Tipo | Nulo | Descripción |
|---|---|---|---|
| `id_producto` | BIGINT (PK, AUTO_INCREMENT) | No | Identificador único del producto |
| `nombre` | VARCHAR(150) | No | Nombre del producto |
| `descripcion` | VARCHAR(500) | Sí | Descripción detallada |
| `precio` | DECIMAL(15,2) | No | Precio del producto |
| `cantidad_disponible` | INT | No (def 0) | Stock disponible |
| `marca` | VARCHAR(100) | Sí | Marca del fabricante |
| `categoria` | VARCHAR(100) | Sí | Categoría comercial |
| `activo` | BOOLEAN | No (def TRUE) | Si el producto está activo |
| `fecha_registro` | DATETIME | No | Fecha de alta del producto |

---

### `deseos_productos`

Productos que un cliente desea adquirir en el futuro. Cada fila representa un deseo individual y guarda las unidades y una nota personal opcional.

| Columna | Tipo | Nulo | Descripción |
|---|---|---|---|
| `id_deseo` | BIGINT (PK, AUTO_INCREMENT) | No | Identificador del deseo |
| `id_cliente` | BIGINT (FK → clientes) | No | Cliente dueño del deseo |
| `id_producto` | BIGINT (FK → productos) | No | Producto deseado |
| `unidades` | INT | No | Cantidad deseada |
| `fecha_agregado` | DATETIME | No | Fecha en que se agregó |
| `nota` | VARCHAR(255) | Sí | Nota personal del cliente |

**Relaciones:**
- `id_cliente` referencia a `clientes(id_cliente)`
- `id_producto` referencia a `productos(id_producto)`

---

### `registro_movimientos`

Histórico de todas las acciones realizadas sobre la lista de deseos. Cada vez que un cliente agrega, modifica o elimina un deseo, se inserta un registro aquí. Cumple el requisito de **almacenar el histórico de registros**.

| Columna | Tipo | Nulo | Descripción |
|---|---|---|---|
| `id_movimiento` | BIGINT (PK, AUTO_INCREMENT) | No | Identificador del movimiento |
| `id_cliente` | BIGINT (FK → clientes) | No | Cliente que realizó la acción |
| `id_producto` | BIGINT (FK → productos) | No | Producto afectado |
| `unidades` | INT | No | Unidades involucradas |
| `tipo_movimiento` | VARCHAR(20) | No | `AGREGADO`, `ACTUALIZADO` o `ELIMINADO` |
| `nota` | VARCHAR(255) | Sí | Nota del momento del movimiento |
| `fecha_movimiento` | DATETIME | No | Cuándo ocurrió la acción |

**Relaciones:**
- `id_cliente` referencia a `clientes(id_cliente)`
- `id_producto` referencia a `productos(id_producto)`

---

## Diagrama textual de relaciones

```
clientes (1) ─────────< (N) deseos_productos (N) >───────── (1) productos
   │                                                              │
   │                                                              │
   └───────< (N) registro_movimientos (N) >──────────────────────┘
```

Un cliente puede tener **N deseos** y **N movimientos** registrados.
Un producto puede estar en **N listas de deseos** y haber sido afectado en **N movimientos**.

---

## Justificación del tipo de BD

Se eligió una **base de datos relacional (MySQL)** porque:

1. **Datos estructurados**: las 4 entidades tienen un esquema fijo y bien definido.
2. **Relaciones claras**: hay relaciones uno-a-muchos entre cliente-deseos, cliente-movimientos, producto-deseos y producto-movimientos. Una BD relacional con llaves foráneas representa esto de forma natural.
3. **Integridad referencial**: las llaves foráneas garantizan que no existan deseos ni movimientos huérfanos (sin cliente o sin producto válido).
4. **Consultas SQL**: permite hacer JOINs eficientes para obtener detalles cruzados (ej. los deseos con la información completa del producto).
