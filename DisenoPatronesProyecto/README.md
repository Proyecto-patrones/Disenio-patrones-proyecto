# SafeLocker — Sistema de gestión de reserva de casilleros

Proyecto del curso **Diseño de Patrones**. Un empleado de la universidad reserva un casillero a nombre de un alumno
(identificado por su código UTP, tomado del padrón simulado de la universidad en la base de datos: el sistema no registra alumnos), entrega la llave, la recibe de vuelta y el sistema controla los plazos.

- Java 17 · Maven · Swing (solo JDK) · MySQL 8 con JDBC puro (sin ORM)
- Tipografía **Inter** e **Inter SemiBold** incluidas en `src/main/resources/fuentes/` (licencia OFL en `Inter-LICENSE.txt`); se aplican a toda la interfaz con `Estilo.aplicarFuenteGlobal()`.
- Arquitectura **MVC + DAO**: la vista habla con los controladores, estos con la fachada y los servicios, y **solo los DAO escriben SQL**.
- Principios: KISS, DRY, YAGNI y SOLID. Patrones: **Factory Method, Prototype, Facade, Composite, Observer y State** (ninguno más).

## 1. Requisitos

- JDK 17 o superior
- Maven 3.9+
- MySQL 8 en marcha

## 2. Crear la base de datos

```bash
mysql -u root -p < base-de-datos/locker_script.sql
```

El script crea la base `locker` (InnoDB, utf8mb4), las tablas y estos datos iniciales:

- 1 sede (**Lima-Este**) con 3 zonas: **Zona 101** (5×23), **Zona 102** (5×19) y **Zona 103** (5×17). Jerarquía del Composite: **Sede → Zona → Casillero**.
- **Datos de prueba incluidos:** 6 empleados (DNI `20000001` al `20000006`, clave `Empleado123`). Los 295 casilleros los crea el programa al abrirse (Prototype) y el primer administrador lo crea la fábrica de administradores (Factory Method) con los datos de `config.properties`.
- **5000 alumnos** del padrón (código `U23/U24/U25/U26` + 6 dígitos, p. ej. `U24310545`, correo `U24310545@utp.edu.pe`). El primero es el alumno de prueba *Jorge Pérez* (`U24310545`). Otro alumno útil para probar: `U24310656` (Juan Pérez García).
- Las **reservas de prueba para la exposición** están aparte, en `base-de-datos/datos_expo.sql` (ver sección 4). Solo insertan reservas y marcan casilleros ocupados; no crean personas ni casilleros y no cambian ningún patrón.
- El script ya borra y recrea la base (`DROP DATABASE IF EXISTS locker`), así que basta con volver a ejecutarlo para empezar de cero.

## 3. Configurar

Edita `config.properties` (está en `.gitignore`, nunca se sube):

| Clave | Para qué |
|---|---|
| `db.url`, `db.usuario`, `db.clave` | Conexión a MySQL |
| `admin.dni`, `admin.nombres`, `admin.apellidos`, `admin.telefono` | Datos del primer administrador |
| `admin.clave` | Contraseña del primer administrador (mínimo 8 caracteres; **obligatoria**) |

> ⚠️ El administrador de `config.properties` se crea al iniciar **solo si no existe ningún administrador activo**. Cambia las claves de prueba antes de usar el sistema fuera de clase.

## 4. Ejecutar

```bash
mvn test                      # pruebas JUnit 5 (sin base de datos)
mvn package                   # genera target/safelocker.jar (ejecutable)
java -jar target/safelocker.jar
```

**Orden para la exposición:** 1) `locker_script.sql`; 2) abrir el programa una vez (crea los 295 casilleros y el administrador) y cerrarlo; 3) ejecutar `base-de-datos/datos_expo.sql` el mismo día, antes de las 11:20; 4) abrir el programa y mostrar los patrones en acción.

Al iniciar, el sistema (clase `Aplicacion`, raíz de composición):

1. crea los **295 casilleros** (solo si faltan; el script ya los trae) clonando un casillero modelo por zona (`InicializadorCasilleros` es el cliente; `Prototipo` la interfaz; `Casillero` el prototipo concreto) — solo los que falten;
2. crea el **primer administrador** con `RegistroAdministrador` (`InicializadorAdministrador`, Factory Method) — solo si no hay ninguno.

Ingreso: **usuario = DNI** del empleado, y su contraseña.

## 5. Módulos

| Módulo | Quién | Qué hace |
|---|---|---|
| **Inicio** | todos | Totales *generales* de reservas Pendientes, Activas y Atrasadas + tabla del **tipo elegido** (Pendientes del día, Activas o Atrasadas), con columna de **duración**, búsqueda por Hora/Estudiante/Casillero/Estado, orden por Hora/Estudiante/Casillero y páginas de 10 en 10 (Ir al inicio, Anterior, número de página, Siguiente, Ir al final) |
| **Reservar** | todos | Fecha, hora, zona y **código del estudiante** (se busca en la BD). Mapa de la zona: Disponible (verde), Pendiente (naranja), Ocupado (plomo), Atrasado (morado), Seleccionado (azul) |
| **Entregar Llave** | todos | PENDIENTE → ACTIVA, o cancelar la reserva. La ficha muestra también la **duración** de la reserva |
| **Recibir Llave** | todos | ACTIVA/TIEMPO CUMPLIDO → FINALIZADA. Muestra el tiempo restante o **RESERVA FUERA DEL LÍMITE** en rojo |
| **Administración** | solo ADMINISTRADOR | Registrar (empleado o administrador, según el rol elegido), actualizar, eliminar (lógico) y limpiar empleados |

## 6. Reglas de negocio implementadas

- **Estados de la reserva:** Pendiente → Activa → (Tiempo cumplido) → Finalizada; Pendiente → Cancelada (diagrama en `docs/flujo-estados-reserva.png`).
- Desde la hora reservada hay **15 minutos** para recoger la llave; si no, la reserva pasa de PENDIENTE a CANCELADA (no recogida). Se aplica automáticamente cada 30 s y cada vez que se consulta una reserva.
- **Ventana de reserva:** solo se puede reservar desde el momento actual hasta el final de **hoy + 2 días** (ej.: si hoy es lunes 15:00, solo lo que queda del lunes, todo el martes y todo el miércoles). El calendario deshabilita las demás fechas y `ReservaFacade.validarInicio` lo valida.
- **Duración elegible: 1, 2, 3 o 4 días** (`Reserva.DURACION_MINIMA_DIAS/MAXIMA_DIAS`, columna `reserva.dias`). Al cumplirse, una reserva ACTIVA pasa a TIEMPO CUMPLIDO y **el casillero sigue ocupado hasta que se reciba la llave**.
- **Una sola reserva vigente por alumno** (Pendiente, Activa o Tiempo cumplido).
- Un casillero puede tener reservas en franjas que no se solapan (la disponibilidad se calcula por fecha y hora, así una reserva a futuro no interfiere con otra).
- La llave se entrega el mismo día de la reserva, desde 15 minutos antes de la hora reservada y hasta 15 minutos después.
- Validaciones: DNI de 8 dígitos único; teléfono de 9 dígitos; contraseña ≥ 8 (hash PBKDF2 con sal); nombres y apellidos obligatorios.
- Eliminar un empleado es un borrado lógico y solo si **no tiene reservas**; si las tiene se sugiere pasarlo a INACTIVO. Un administrador no puede eliminarse ni inactivarse a sí mismo.
- Todos los errores salen como mensajes en español (`JOptionPane`), nunca trazas.

## 7. Estructura

```
src/main/java/com/locker
├── Aplicacion.java            raíz de composición (todo se ensambla a mano aquí)
├── config/                    Configuracion, ConexionBD (clase normal, NO Singleton)
├── excepcion/                 NegocioException y derivadas, AccesoDatosException
├── modelo/
│   ├── persona/               Persona (producto), PersonaBase, Empleado, Administrador, Alumno (padrón, solo lectura), Rol, EstadoPersona, DatosPersona
│   ├── registro/              Registro (creador Factory Method), RegistroEmpleado (fábrica de empleados), RegistroAdministrador (fábrica de administradores)
│   ├── casillero/             Prototipo (interfaz Prototype), Casillero (prototipo concreto + hoja Composite), GrupoCasilleros (compuesto), Zona (grupo de casilleros), Sede (grupo de zonas)
│   ├── reserva/               Reserva (contexto State), EstadoReserva y los 5 estados (EstadoPendiente, EstadoActiva...)
│   └── notificacion/          Sujeto, Observador, NotificadorReservas (sujeto concreto), ObservadorCorreo (el estudiante: correo simulado); también observa ControladorReservar
├── dao/                       interfaces de acceso a datos      dao/mysql/  implementaciones JDBC
├── servicio/                  ReservaFacade, ServicioClaves, ServicioAutenticacion, ServicioEmpleados, Inicializadores
├── controlador/               un controlador por módulo (MVC)
└── vista/                     Swing: ventanas, paneles y componentes/ (iconos, botones, tarjetas)
src/test/java/com/locker   pruebas JUnit 5 + falsos/ (DAO en memoria)
base-de-datos/locker_script.sql   esquema, datos iniciales y datos de prueba
docs/                          flujo-estados-reserva.png (diagrama de estados del patrón State)
```

## 8. Pruebas (JUnit 5, sin BD ni correo)

State (todas las transiciones permitidas y rechazadas) · Prototype (mismo tipo/zona, estado distinto, 115 en la Zona 101, 295 en total) ·
Composite (jerarquía Sede → Zonas 101/102/103 → Casilleros, totales y disponibles) · Factory Method (fábrica de empleados y fábrica de administradores, validaciones con DAO falso) · Observer (el estudiante se suscribe, recibe su correo simulado y se retira; avisa a todos aunque uno falle) ·
Contraseñas y login · Fachada (ciclo completo de reserva con DAO en memoria y listado de Inicio por tipo) · Consulta de reservas (búsqueda sin tildes, orden y tipos) · Paginador (páginas de 10, límites y numeración continua).

## 9. Notas para el equipo

- **`.gitignore`:** no se tocó el del equipo. Agrega las líneas que falten de `.gitignore.agregar` (`target/`, `config.properties`, archivos de IDE) y luego borra ese archivo. `CODEOWNERS` no se modificó. Todo el trabajo va en la rama `develop`.
- **Concurrencia:** la fachada serializa sus operaciones dentro de un mismo programa. Si varios equipos reservaran a la vez contra la misma BD, el siguiente paso sería un bloqueo de fila (`SELECT … FOR UPDATE`) en el DAO.

## 10. SOLID y antipatrón (para el informe)

- **SRP (responsabilidad única):** cada capa y clase hace una sola cosa. Solo los DAO escriben SQL (`dao/mysql`), los controladores solo conectan vista y servicios, `ServicioClaves` solo maneja contraseñas y `Paginador` solo pagina.
- **DIP (inversión de dependencias):** `ReservaFacade`, `ServicioEmpleados`, `ServicioAutenticacion` y las fábricas (`Registro`) dependen de interfaces (`AlumnoDAO`, `EmpleadoDAO`, `ReservaDAO`…), no de las clases MySQL. Por eso las pruebas usan DAO en memoria (`src/test/java/com/locker/falsos`) sin tocar la base de datos. Las implementaciones concretas solo se eligen en `Aplicacion` (raíz de composición).
- **OCP (abierto/cerrado), extra:** agregar un nuevo tipo de estado de reserva o una nueva fábrica de personal no obliga a modificar `Reserva` ni `Registro`.
- **Antipatrón evitado: God Object.** Ninguna clase concentra todo el sistema: la lógica de reservas está repartida entre `Reserva` + estados (State), `ReservaFacade` (solo coordina), los DAO (datos) y los controladores/vistas (interfaz). Tampoco se usó Singleton para la conexión (`ConexionBD` es una clase normal que se inyecta).
