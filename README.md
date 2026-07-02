# Sistema de Control de Estacionamiento

**Tecnológico de Estudios Superiores de Tianguistenco**  
Ingeniería en Sistemas Computacionales

---

## Descripción

Aplicación de escritorio desarrollada en **Java Swing + MySQL** para el control de entrada y salida de vehículos en un estacionamiento. Incluye registro de tickets, cobro automático, dashboard en tiempo real y reportes por rango de fechas.

---

## Requisitos previos

| Herramienta | Versión mínima |
|---|---|
| JDK | 21 (LTS) o superior |
| Apache Maven | 3.8+ |
| MySQL Server | 8.0+ |
| NetBeans IDE | 17+ (o cualquier IDE con soporte Maven) |

> MySQL Workbench es opcional pero recomendado para ejecutar el script inicial.

---

## Instalación y configuración

### 1 · Clonar / abrir el proyecto

Abre NetBeans y selecciona **File → Open Project**, navega hasta la carpeta `Estacionamiento` y ábrela. Maven descargará las dependencias automáticamente (MySQL Connector + FlatLaf).

### 2 · Crear la base de datos

Ejecuta el script SQL en MySQL Workbench (o desde la terminal):

```sql
-- En MySQL Workbench: File → Open SQL Script
-- Selecciona: src/main/resources/sql/database.sql
-- Ejecuta con Ctrl+Shift+Enter
```

O desde terminal:

```bash
mysql -u root -p < src/main/resources/sql/database.sql
```

El script crea:
- Base de datos `estacionamiento_db`
- 6 tablas (`usuarios`, `vehiculos`, `espacios`, `tarifas`, `tickets`, `pagos`)
- Índices de optimización
- 2 vistas SQL (`vista_tickets_activos`, `vista_reporte_diario`)
- Datos iniciales (usuarios, tarifas y 28 espacios)

### 3 · Configurar credenciales

Edita el archivo `src/main/resources/config.properties`:

```properties
db.url=jdbc:mysql://localhost:3306/estacionamiento_db?useSSL=false&serverTimezone=America/Mexico_City&allowPublicKeyRetrieval=true
db.user=root
db.password=TU_CONTRASEÑA_AQUI
```

Reemplaza `TU_CONTRASEÑA_AQUI` con la contraseña de tu usuario MySQL.

### 4 · Compilar y ejecutar

**Desde NetBeans:** botón ▶ Run Project (F6)

**Desde terminal:**
```bash
mvn clean package
mvn exec:java
```

---

## Usuarios por defecto

| Usuario | Contraseña | Rol | Permisos |
|---|---|---|---|
| `admin` | `admin123` | ADMIN | Acceso total + Configuración |
| `operador1` | `op123` | OPERADOR | Entrada, Salida, Reportes |

> Puedes crear más usuarios desde el panel **Configuración → Usuarios** (solo ADMIN).

---

## Guía de uso

### Pantalla de inicio de sesión

Al ejecutar la aplicación aparece la pantalla de login. Ingresa tu usuario y contraseña y presiona **Iniciar Sesión** o `Enter`.

Si las credenciales de la base de datos son incorrectas, la app mostrará un mensaje de error con los pasos para solucionarlo antes de abrir el login.

---

### Dashboard (Panel principal)

Se muestra al iniciar sesión. Presenta:

- **4 tarjetas de estadísticas** — Total de espacios, Disponibles, Ocupados e Ingresos del día.
- **Mapa visual de espacios** — Cuadros de colores: 🟢 verde = disponible, 🔴 rojo = ocupado. Pasa el cursor sobre uno para ver el tipo y nivel.
- **Tabla de vehículos activos** — Lista todos los tickets abiertos en tiempo real con placa, espacio y tiempo de estadía.

> El dashboard se actualiza automáticamente cada 30 segundos.

---

### Entrada de vehículo

Navega al panel **Entrada** en la barra lateral.

**Paso 1 — Buscar vehículo:**
1. Escribe la placa en el campo correspondiente (ej. `ABC-123`).
2. Presiona **Buscar** o `Enter`.
   - Si el vehículo ya existe, sus datos se cargan automáticamente.
   - Si es nuevo, completa los campos de marca, modelo y color.

**Paso 2 — Datos del vehículo:**
- Selecciona el **tipo** (AUTO / MOTO / CAMION). Esto filtra los espacios disponibles.
- Los campos marca, modelo y color son opcionales.

**Paso 3 — Asignar espacio:**
- El combo muestra solo los espacios **disponibles** para el tipo seleccionado.
- Presiona **↻ Recargar** si necesitas actualizar la lista.

**Finalizar:**
- Haz clic en **✔ Registrar Entrada**.
- Se genera automáticamente un número de ticket con formato `EST-YYYYMMDD-NNNNN`.
- El espacio se marca como ocupado en el mapa del dashboard.

---

### Salida y cobro

Navega al panel **Salida / Pago** en la barra lateral.

**Buscar el ticket:**
- Escribe el **número de ticket** (ej. `EST-20260702-00001`) o la **placa** del vehículo en la barra de búsqueda superior.
- Presiona **Buscar ticket** o `Enter`.
- Se muestran todos los detalles: placa, espacio, hora de entrada, tiempo transcurrido y **total a cobrar**.

**Cálculo del costo:**
- Se cobra por fracciones de 15 minutos.
- Tarifa mínima: precio de fracción (primeros 15 min).
- Tarifa completa: precio/hora × horas (redondeado al cuarto de hora superior).

**Procesar el pago:**
1. Selecciona el método de pago: **Efectivo** o **Tarjeta**.
2. Si es efectivo, ingresa el monto recibido — el cambio se calcula automáticamente.
3. Haz clic en **Procesar Pago y Salida →**.
4. El espacio queda libre y el ticket se cierra.

---

### Reportes

Navega al panel **Reportes** en la barra lateral.

1. Ingresa el rango de fechas en formato `YYYY-MM-DD` (por defecto: inicio del mes hasta hoy).
2. Haz clic en **Generar Reporte**.
3. Se muestran:
   - **Resumen diario** — vehículos atendidos, ingresos totales y promedio de horas por día.
   - **Detalle de pagos** — registro completo de cada ticket cobrado en el período.
4. El panel lateral muestra los totales del período seleccionado.

---

### Configuración *(solo ADMIN)*

Navega al panel **Configuración** en la barra lateral (visible únicamente para usuarios ADMIN).

**Tarifas:**
- Edita directamente los valores de precio/hora y fracción en la tabla.
- Haz clic en **Guardar Cambios** para confirmar.
- Puedes activar/desactivar tarifas con el checkbox de la columna "Activo".

**Espacios:**
- Vista de todos los espacios del estacionamiento.
- Usa **Ver Conteo** para un resumen rápido de disponibilidad.

**Usuarios:**
- Lista de todos los usuarios registrados.
- Haz clic en **Nuevo Usuario** para crear uno adicional.

---

## Estructura del proyecto

```
Estacionamiento/
├── pom.xml                          # Dependencias Maven (MySQL + FlatLaf)
└── src/main/
    ├── resources/
    │   ├── config.properties        # Credenciales de conexión a MySQL
    │   └── sql/
    │       └── database.sql         # Script de creación de BD
    └── java/com/mycompany/estacionamiento/
        ├── Estacionamiento.java     # Punto de entrada (main)
        ├── ConexionDB.java          # Conexión a MySQL
        ├── util/
        │   └── HashUtil.java        # Hashing SHA-256 para contraseñas
        ├── models/                  # Entidades del dominio
        │   ├── Usuario.java
        │   ├── Vehiculo.java
        │   ├── Espacio.java
        │   ├── Tarifa.java
        │   ├── Ticket.java
        │   └── Pago.java
        ├── dao/                     # Acceso a datos (SQL con PreparedStatement)
        │   ├── UsuarioDAO.java
        │   ├── VehiculoDAO.java
        │   ├── EspacioDAO.java
        │   ├── TarifaDAO.java
        │   ├── TicketDAO.java
        │   └── PagoDAO.java
        └── ui/                      # Interfaz gráfica (Java Swing + FlatLaf)
            ├── LoginFrame.java
            ├── MainFrame.java
            ├── DashboardPanel.java
            ├── EntradaVehiculoPanel.java
            ├── SalidaVehiculoPanel.java
            ├── ReportesPanel.java
            └── ConfiguracionPanel.java
```

---

## Dependencias

| Librería | Versión | Uso |
|---|---|---|
| `mysql-connector-j` | 8.3.0 | Driver JDBC para MySQL |
| `flatlaf` | 3.4.1 | Look & feel moderno para Swing |

---

## Solución de problemas comunes

**La app muestra "Error de Conexión" al iniciar**
- Verifica que MySQL esté corriendo en `localhost:3306`.
- Confirma que la base de datos `estacionamiento_db` existe (ejecuta el script SQL).
- Revisa la contraseña en `src/main/resources/config.properties`.

**Maven no descarga las dependencias**
- Verifica tu conexión a internet.
- En NetBeans: clic derecho en el proyecto → *Clean and Build*.
- Desde terminal: `mvn dependency:resolve`.

**Error al compilar: "release version 21 not supported"**
- Instala JDK 21 o superior desde [adoptium.net](https://adoptium.net).
- En NetBeans: Tools → Java Platforms → verifica que JDK 21 esté registrado.

**Los espacios no se actualizan en el dashboard**
- El dashboard se refresca automáticamente cada 30 s.
- También puedes navegar a otro panel y volver al Dashboard para forzar la actualización.
