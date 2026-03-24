# Esquema de Base de Datos - MultiStock

## Descripción General
MultiStock es un sistema de gestión de inventario centralizado que permite a múltiples sucursales/almacenes gestionar stock de productos de forma integrada.

## Diagrama de Entidades-Relaciones (ERD)
Ubicación del diagrama visual: `./erd.svg`

## Entidades Principales

### 1. **Empresa**
Representa una organización que gestiona inventario en múltiples ubicaciones.

| Campo | Tipo | Descripción |
|-------|------|-------------|
| `id_empresa` | INT (PK) | Identificador único |
| `nombre` | VARCHAR(255) | Nombre de la empresa |
| `RFC` | VARCHAR(20) | Registro Federal de Contribuyentes |
| `razon_social` | VARCHAR(255) | Razón social legal |
| `telefono` | VARCHAR(15) | Teléfono de contacto |
| `email` | VARCHAR(100) | Email corporativo |
| `estado_activo` | BOOLEAN | Indica si la empresa está activa |
| `fecha_creacion` | DATETIME | Fecha de alta en el sistema |

### 2. **Sucursal**
Ubicación física donde se almacena y gestiona inventario.

| Campo | Tipo | Descripción |
|-------|------|-------------|
| `id_sucursal` | INT (PK) | Identificador único |
| `id_empresa` | INT (FK) | Referencia a Empresa |
| `nombre` | VARCHAR(255) | Nombre de la sucursal |
| `calle` | VARCHAR(100) | Dirección - calle |
| `numero` | VARCHAR(10) | Número de dirección |
| `ciudad` | VARCHAR(100) | Ciudad |
| `estado` | VARCHAR(100) | Estado/Provincia |
| `codigo_postal` | VARCHAR(10) | Código postal |
| `telefono` | VARCHAR(15) | Teléfono local |
| `responsable` | VARCHAR(100) | Nombre del responsable |
| `estado_activo` | BOOLEAN | Indica si la sucursal está activa |

### 3. **Categoría**
Clasificación de productos para ordenamiento y búsqueda.

| Campo | Tipo | Descripción |
|-------|------|-------------|
| `id_categoria` | INT (PK) | Identificador único |
| `id_empresa` | INT (FK) | Referencia a Empresa (categorías por empresa) |
| `nombre` | VARCHAR(100) | Nombre de la categoría |
| `descripcion` | TEXT | Descripción detallada |
| `categoria_padre` | INT (FK) | Referencia para subcategorías |

### 4. **Producto**
Artículo inventariable del sistema.

| Campo | Tipo | Descripción |
|-------|------|-------------|
| `id_producto` | INT (PK) | Identificador único |
| `id_empresa` | INT (FK) | Referencia a Empresa |
| `id_categoria` | INT (FK) | Referencia a Categoría |
| `codigo_sku` | VARCHAR(50) | Código SKU único |
| `nombre` | VARCHAR(255) | Nombre del producto |
| `descripcion` | TEXT | Descripción del producto |
| `precio_compra` | DECIMAL(10,2) | Precio de costo |
| `precio_venta` | DECIMAL(10,2) | Precio de venta público |
| `unidad_medida` | VARCHAR(20) | ej: kg, litro, unidad |
| `estado_activo` | BOOLEAN | Producto disponible para venta |
| `fecha_creacion` | DATETIME | Fecha de registro |

### 5. **Stock**
Cantidad de producto disponible en cada sucursal.

| Campo | Tipo | Descripción |
|-------|------|-------------|
| `id_stock` | INT (PK) | Identificador único |
| `id_producto` | INT (FK) | Referencia a Producto |
| `id_sucursal` | INT (FK) | Referencia a Sucursal |
| `cantidad_disponible` | DECIMAL(10,3) | Stock actual |
| `cantidad_minima` | DECIMAL(10,3) | Stock mínimo de alerta |
| `cantidad_maxima` | DECIMAL(10,3) | Stock máximo permitido |
| `fecha_actualizacion` | DATETIME | Última vez que se modificó |

### 6. **Movimiento**
Registro de cada transacción que afecta el inventario (compra, venta, ajuste, etc).

| Campo | Tipo | Descripción |
|-------|------|-------------|
| `id_movimiento` | INT (PK) | Identificador único |
| `id_stock` | INT (FK) | Referencia a Stock |
| `id_usuario` | INT (FK) | Usuario que registra el movimiento |
| `tipo_movimiento` | ENUM | Compra, Venta, Ajuste, Transferencia, Devolución |
| `cantidad` | DECIMAL(10,3) | Cantidad movida |
| `cantidad_anterior` | DECIMAL(10,3) | Stock antes del movimiento |
| `cantidad_nueva` | DECIMAL(10,3) | Stock después del movimiento |
| `observaciones` | TEXT | Notas adicionales |
| `fecha_movimiento` | DATETIME | Fecha/hora del movimiento |
| `numero_documento` | VARCHAR(50) | Referencia (factura, nota, etc) |

### 7. **Usuario**
Personal autorizado para trabajar en el sistema.

| Campo | Tipo | Descripción |
|-------|------|-------------|
| `id_usuario` | INT (PK) | Identificador único |
| `id_empresa` | INT (FK) | Referencia a Empresa |
| `id_sucursal` | INT (FK) | Sucursal asignada (puede ser central) |
| `nombre` | VARCHAR(100) | Nombre completo |
| `email` | VARCHAR(100) | Email corporativo |
| `usuario` | VARCHAR(50) | Username para login |
| `contraseña_hash` | VARCHAR(255) | Contraseña hasheada |
| `rol` | ENUM | Admin, Gerente, Operario, Visualizador |
| `estado_activo` | BOOLEAN | Usuario activo |
| `fecha_creacion` | DATETIME | Fecha de Alta |
| `ultimo_acceso` | DATETIME | Último login registrado |

### 8. **Transferencia**
Movimiento de stock entre sucursales.

| Campo | Tipo | Descripción |
|-------|------|-------------|
| `id_transferencia` | INT (PK) | Identificador único |
| `id_producto` | INT (FK) | Referencia a Producto |
| `id_sucursal_origen` | INT (FK) | Sucursal que envía |
| `id_sucursal_destino` | INT (FK) | Sucursal que recibe |
| `cantidad` | DECIMAL(10,3) | Cantidad transferida |
| `estado` | ENUM | Solicitada, En Tránsito, Recibida, Cancelada |
| `fecha_solicitud` | DATETIME | Cuándo se solicita |
| `fecha_envio` | DATETIME | Cuándo se envía |
| `fecha_recepcion` | DATETIME | Cuándo se recibe |
| `observaciones` | TEXT | Notas generales |

### 9. **Proveedor**
Empresas que abastecen de productos.

| Campo | Tipo | Descripción |
|-------|------|-------------|
| `id_proveedor` | INT (PK) | Identificador único |
| `id_empresa` | INT (FK) | Referencia a Empresa |
| `nombre` | VARCHAR(255) | Nombre comercial |
| `RFC` | VARCHAR(20) | Registro Federal de Contribuyentes |
| `contacto` | VARCHAR(100) | Persona de contacto |
| `telefono` | VARCHAR(15) | Teléfono |
| `email` | VARCHAR(100) | Email |
| `calle` | VARCHAR(100) | Dirección |
| `numero` | VARCHAR(10) | Número de dirección |
| `ciudad` | VARCHAR(100) | Ciudad |
| `estado_activo` | BOOLEAN | Proveedor disponible |

### 10. **Precio_Histórico**
Registro de cambios de precios de productos (auditoría).

| Campo | Tipo | Descripción |
|-------|------|-------------|
| `id_precio_historico` | INT (PK) | Identificador único |
| `id_producto` | INT (FK) | Referencia a Producto |
| `precio_anterior` | DECIMAL(10,2) | Precio antes del cambio |
| `precio_nuevo` | DECIMAL(10,2) | Precio después del cambio |
| `id_usuario` | INT (FK) | Quién realizó el cambio |
| `fecha_cambio` | DATETIME | Cuándo cambió |
| `razon_cambio` | TEXT | Motivo del cambio |

## Relaciones Principales

```
Empresa (1) ──→ (N) Sucursal
Empresa (1) ──→ (N) Categoría
Empresa (1) ──→ (N) Producto
Empresa (1) ──→ (N) Usuario
Empresa (1) ──→ (N) Proveedor

Categoría (1) ──→ (N) Producto (jerarquía padre-hijo)

Producto (1) ──→ (N) Stock
Sucursal (1) ──→ (N) Stock

Stock (1) ──→ (N) Movimiento
Usuario (1) ──→ (N) Movimiento

Sucursal (1) ──→ (N) Transferencia (origen)
Sucursal (1) ──→ (N) Transferencia (destino)
Producto (1) ──→ (N) Transferencia

Producto (1) ──→ (N) Precio_Histórico
Usuario (1) ──→ (N) Precio_Histórico
```

## Restricciones y Reglas de Negocio

1. **Unicidad**: `codigo_sku` es único por empresa
2. **Stock Mínimo**: Generar alertas cuando `cantidad_disponible < cantidad_minima`
3. **Transferencias**: Solo entre sucursales de la misma empresa
4. **Auditoría**: Todos los movimientos se registran con usuario y timestamp
5. **Borrado Lógico**: Usar `estado_activo = FALSE` en lugar de DELETE físico
6. **Precios**: `precio_compra ≤ precio_venta`
7. **Inventario Negativo**: No permitir stock negativo (excepto transferencias en tránsito)

## Notas de Implementación

- Usar índices en campos de búsqueda frecuente: `codigo_sku`, `email`, `usuario`
- Crear vistas para reportes de: Stock Bajo, Movimientos por Período, Stock por Sucursal
- Implementar triggers para actualizar `fecha_actualizacion` en tabla Stock
- Logs de auditoría para cambios sensibles (eliminar usuarios, cambios de precio)
- Considerar particionamiento por fecha en tabla `Movimiento` (datos históricos grandes)
