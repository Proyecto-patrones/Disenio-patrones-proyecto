# SafeLocker — Sistema de gestión de reserva de casilleros

Proyecto del curso **Diseño de Patrones**. Un empleado de la universidad reserva un casillero a nombre de un alumno
(identificado por su código UTP), entrega la llave, la recibe de vuelta y el sistema controla los plazos.

- Java 17 · Maven · Swing (solo JDK) · MySQL 8 con JDBC puro (sin ORM)
- Arquitectura **MVC + DAO**: la vista habla con los controladores, estos con la fachada y los servicios, y **solo los DAO escriben SQL**.
- Principios: KISS, DRY, YAGNI y SOLID. Patrones: **Factory Method, Prototype, Facade, Composite, Observer y State** (ninguno más).

## 1. Requisitos

- JDK 17 o superior
- Maven 3.9+
- MySQL 8 en marcha

## 2. Crear la base de datos

```bash
mysql -u root -p < database/schema.sql
```

El script crea la base `safelocker` (InnoDB, utf8mb4), las tablas y estos datos iniciales:

- 2 lugares y 3 zonas (Zona 1: 5×23, Zona 2: 5×19, Zona 3: 5×17).
- **5000 alumnos** del padrón (código `U23/U24/U25/U26` + 6 dígitos, p. ej. `U24310545`, correo `U24310545@utp.edu.pe`). El primero es el alumno de prueba *Jorge Pérez* (`U24310545`). Otro alumno útil para probar: `U24310656` (Juan Pérez García).
- **No** inserta casilleros ni administrador (ver sección 4). Si necesitas empezar de cero: `DROP DATABASE safelocker;` y vuelve a ejecutar el script.

## 3. Configurar

```bash
cp config.example.properties config.properties
```

Edita `config.properties` (está en `.gitignore`, nunca se sube):

| Clave | Para qué |
|---|---|
| `db.url`, `db.usuario`, `db.clave` | Conexión a MySQL |
| `admin.dni`, `admin.nombres`, `admin.apellidos`, `admin.telefono` | Datos del primer administrador |
| `admin.clave` | Contraseña del primer administrador (mínimo 8 caracteres; **obligatoria**) |

> ⚠️ **El equipo debe cambiar `admin.dni` y `admin.clave` antes de usar el sistema.** Ninguna contraseña ni hash está escrito en el repositorio:
> el primer administrador se crea al iniciar, con estos valores, solo si todavía no existe ningún administrador activo.

## 4. Ejecutar

```bash
mvn test                      # pruebas JUnit 5 (sin base de datos)
mvn package                   # genera target/safelocker.jar (ejecutable)
java -jar target/safelocker.jar
```

Al iniciar, el sistema (clase `Aplicacion`, raíz de composición):

1. crea los **295 casilleros** clonando un casillero modelo por zona (`InicializadorCasilleros`, Prototype) — solo los que falten;
2. crea el **primer administrador** con `RegistroEmpleado` (`InicializadorAdministrador`, Factory Method) — solo si no hay ninguno.

Ingreso: **usuario = DNI** del empleado, y su contraseña.

## 5. Módulos

| Módulo | Quién | Qué hace |
|---|---|---|
| **Inicio** | todos | Totales *generales* de reservas Pendientes, Activas y Atrasadas + tabla de las pendientes **del día** |
| **Reservar** | todos | Fecha, hora, zona y **código del estudiante** (se busca en la BD). Mapa de la zona: Disponible (verde), Pendiente (naranja), Ocupado (plomo), Seleccionado (azul) |
| **Entregar Llave** | todos | PENDIENTE → ACTIVA, o cancelar la reserva |
| **Recibir Llave** | todos | ACTIVA/TIEMPO CUMPLIDO → FINALIZADA. Muestra el tiempo restante o **RESERVA FUERA DEL LÍMITE** en rojo |
| **Administración** | solo ADMINISTRADOR | Registrar, actualizar, eliminar (lógico) y limpiar empleados |

## 6. Reglas de negocio implementadas

- **Estados de la reserva:** Pendiente → Activa → (Tiempo cumplido) → Finalizada; Pendiente → Cancelada (ver `docs/flujo-estados-reserva.png`).
- Desde la hora reservada hay **15 minutos** para recoger la llave; si no, la reserva pasa de PENDIENTE a CANCELADA (no recogida). Se aplica automáticamente cada 30 s y cada vez que se consulta una reserva.
- **Ventana de reserva:** solo se puede reservar desde el momento actual hasta el final de **hoy + 2 días** (ej.: si hoy es lunes 15:00, solo lo que queda del lunes, todo el martes y todo el miércoles). El calendario deshabilita las demás fechas y `ReservaFacade.validarInicio` lo valida.
- **Duración elegible: 1, 2, 3 o 4 días** (`Reserva.DURACION_MINIMA_DIAS/MAXIMA_DIAS`, columna `reserva.dias`). Al cumplirse, una reserva ACTIVA pasa a TIEMPO CUMPLIDO y **el casillero sigue ocupado hasta que se reciba la llave**.
- **Una sola reserva vigente por alumno** (Pendiente, Activa o Tiempo cumplido).
- Un casillero puede tener reservas en franjas que no se solapan (la disponibilidad se calcula por fecha y hora, así una reserva a futuro no interfiere con otra).
- La llave se entrega desde el **día** de la reserva (no antes) y dentro de los 15 minutos desde la hora reservada.
- Validaciones: DNI de 8 dígitos único; teléfono de 9 dígitos; contraseña ≥ 8 (hash PBKDF2 con sal); correo válido (alumnos); nombres y apellidos obligatorios.
- Eliminar un empleado es un borrado lógico y solo si **no tiene reservas**; si las tiene se sugiere pasarlo a INACTIVO. Un administrador no puede eliminarse ni inactivarse a sí mismo.
- Todos los errores salen como mensajes en español (`JOptionPane`), nunca trazas.

## 7. Estructura

```
src/main/java/com/safelocker
├── Aplicacion.java            raíz de composición (todo se ensambla a mano aquí)
├── config/                    Configuracion, ConexionBD (clase normal, NO Singleton)
├── excepcion/                 NegocioException y derivadas, AccesoDatosException
├── modelo/
│   ├── persona/               Persona (producto), PersonaBase, Alumno, Empleado, Rol, EstadoPersona, DatosPersona
│   ├── registro/              Registro (creador Factory Method), RegistroAlumno, RegistroEmpleado
│   ├── casillero/             Casillero (Prototype + hoja Composite), GrupoCasilleros, Zona, Lugar
│   ├── reserva/               Reserva (contexto State), EstadoReserva y los 5 estados (EstadoPendiente, EstadoActiva...)
│   └── notificacion/          Sujeto, Observador, NotificadorReservas (sujeto concreto), ObservadorBitacora
├── dao/                       interfaces de acceso a datos      dao/mysql/  implementaciones JDBC
├── servicio/                  ReservaFacade, ServicioClaves, ServicioAutenticacion, ServicioEmpleados, Inicializadores
├── controlador/               un controlador por módulo (MVC)
└── vista/                     Swing: ventanas, paneles y componentes/ (iconos, botones, tarjetas)
src/test/java/com/safelocker   pruebas JUnit 5 + falsos/ (DAO en memoria)
database/schema.sql            esquema y datos iniciales
docs/                          CUADRO_GUIA.md (exposición), flujo-estados-reserva.png, capturas/
```

## 8. Pruebas (JUnit 5, sin BD ni correo)

State (todas las transiciones permitidas y rechazadas) · Prototype (mismo tipo/zona, estado distinto, 115 en la Zona 1, 295 en total) ·
Composite (totales y disponibles) · Factory Method (tipos creados, validaciones con DAO falso) · Observer (avisa a todos aunque uno falle) ·
Contraseñas y login · Fachada (ciclo completo de reserva con DAO en memoria).

## 9. Notas para el equipo

- **`.gitignore`:** no se tocó el del equipo. Agrega las líneas que falten de `.gitignore.agregar` (`target/`, `config.properties`, archivos de IDE) y luego borra ese archivo. `CODEOWNERS` no se modificó. Todo el trabajo va en la rama `develop`.
- **Concurrencia:** la fachada serializa sus operaciones dentro de un mismo programa. Si varios equipos reservaran a la vez contra la misma BD, el siguiente paso sería un bloqueo de fila (`SELECT … FOR UPDATE`) en el DAO.
