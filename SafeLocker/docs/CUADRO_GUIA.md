# SafeLocker — Cuadro-guía para la exposición

## 1. Cuadro resumen

| Patrón | Clases donde se aplica | Principio que cumple | Pregunta probable del profesor y respuesta |
|---|---|---|---|
| **Factory Method** (creacional) | `Registro` (creador abstracto, como `Logistica`) · `RegistroAlumno`, `RegistroEmpleado` (creadores concretos) · `Persona` (interfaz producto, como `Transporte`) · `Alumno`, `Empleado` (productos concretos) | **OCP** (otro tipo de persona = otro Registro, sin tocar el código cliente) · **DIP** (el Registro depende de `PersonaDAO`, no de MySQL) · **SRP** (cada Registro valida y fabrica lo suyo) · **DRY** (la validación común vive una sola vez en `Registro.validar`) | *«¿Por qué no un `if (tipo == EMPLEADO)`?»* Porque cada tipo nuevo obligaría a modificar ese `if`. Aquí `ServicioEmpleados` solo conoce `Registro`; el método plantilla `registrar()` valida, llama al método fábrica `crearPersona()` y guarda, sin conocer ninguna clase concreta. Sigue la estructura del ejemplo Logística/Transporte: creador abstracto con método fábrica + producto. |
| **Prototype** (creacional) | `Casillero` (prototipo: `clone()` profundo) · `EstadoCasillero.copiar()` · `InicializadorCasilleros` (cliente que clona) | **DRY** (el casillero modelo se configura una vez) · **KISS** (un clon + cambiar el código) | *«¿Por qué Prototype si `new` es igual de simple?»* Porque el casillero modelo ya viene configurado (tipo estándar, zona, estado inicial) y cada clon solo cambia el código: 295 casilleros salen de 3 prototipos. El clon es **profundo**: su `EstadoCasillero` es otra instancia, así que cambiar uno no afecta al otro (lo prueba `PrototypeCasilleroTest`). El prototipo es el objeto de dominio, nunca el `JButton`. |
| **Facade** (estructural) | `ReservaFacade` (`reservarCasillero`, `ocuparCasillero`, `liberarCasillero`, `cancelarReserva`, `actualizarVencimientos`) | **Bajo acoplamiento** (la vista no conoce DAO, estados ni notificador) · **SRP** (orquesta, no contiene reglas) · **ISP** | *«¿La fachada no es una God class?»* No: solo coordina. Las reglas de transición están en los estados (State), el conteo en el Composite, el SQL en los DAO y el aviso en el Observer. La fachada junta esas piezas en un único punto de entrada para el ciclo de reserva. Diferencia con el ejemplo del profesor (`ControlCineFacade` hace `new` de sus subsistemas): aquí los recibe por constructor y los ensambla `Aplicacion`, para respetar DIP y poder probarla con DAO en memoria. |
| **Composite** (estructural) | `ComponenteCasillero` (interfaz) · `Casillero` (hoja) · `GrupoCasilleros` (compuesto, como `Carpeta`: lista de hijos con `agregar`/`eliminar`) · `Zona`, `Lugar` | **OCP** · **LSP** (hoja y grupo se usan igual) · **DRY** (un solo `GrupoCasilleros` para zona y lugar) · **ISP** (`agregar` no está en la interfaz común) | *«¿Por qué `agregar()` no está en la interfaz?»* Un casillero no puede tener hijos; ponerlo ahí obligaría a la hoja a lanzar excepciones (violaría LSP/ISP). Es un composite «seguro» como `Carpeta`: `agregar`/`eliminar` solo existen en el grupo; `Zona.getCasilleros()` y `Lugar.getZonas()` dan la vista tipada de los hijos. |
| **Observer** (comportamiento) | `Sujeto` y `Observador` (interfaces, como en el ejemplo `Producto`) · `NotificadorReservas` (sujeto concreto: `agregar`, `eliminar`, `notificar`) · `ControladorReservar` y `ObservadorBitacora` (observadores concretos) | **OCP** (otro interesado = otro observador) · **DIP** · **bajo acoplamiento** (la reserva no conoce a quien la escucha) | *«¿Qué pasa si un observador falla?»* El sujeto captura la excepción de cada observador y sigue con los demás; la reserva ya está guardada y no se pierde (lo prueba `ObserverTest`). Hoy los observadores son la pantalla (muestra la confirmación) y la bitácora; no se envía correo (se eliminó Jakarta Mail). |
| **State** (comportamiento) | `EstadoReserva` (interfaz, como `EstadoPedido`) · `EstadoPendiente`, `EstadoActiva`, `EstadoTiempoCumplido`, `EstadoFinalizada`, `EstadoCancelada` (implementan la interfaz directamente) · `Reserva` (contexto, con `setEstado` público) · `CatalogoEstados` | **OCP** (otro estado = otra clase) · **SRP** (cada estado conoce solo sus transiciones) · **LSP** (todos los estados cumplen el mismo contrato) | *«¿Por qué no un `enum` con `switch`?»* Cada operación nueva o estado nuevo obligaría a editar todos los `switch`. Aquí cada estado decide si permite la operación o lanza `OperacionNoPermitidaException`; incluso el paso del tiempo lo decide el estado (`actualizarPorTiempo`). `CatalogoEstados` reconstruye el estado desde la BD con una tabla de búsqueda, sin `if`/`switch`. |

### Otras preguntas transversales

| Pregunta | Respuesta |
|---|---|
| ¿Por qué `ConexionBD` no es un Singleton? | Un Singleton esconde una dependencia global y complica las pruebas. Es una clase normal creada en `Aplicacion` y pasada por constructor a cada DAO (**DIP**). |
| ¿Dónde está la inyección de dependencias? | En `Aplicacion` (raíz de composición): crea todo a mano y se lo pasa a quien lo necesita. Sin frameworks. |
| ¿Los DAO son un patrón? | No los presentamos como patrón: son clases de acceso a datos; las interfaces (`AlumnoDAO`, `ReservaDAO`…) permiten probar con DAO falsos (DIP). |
| ¿Por qué `PersonaDAO`, `AlumnoDAO` y `EmpleadoDAO` separados? | **ISP**: `Registro` solo necesita `insertar` y `existeDni`; el login solo `buscarPorDni`; la fachada solo `buscarPorCodigo`. |
| ¿Cómo evitan duplicar lógica? | Validación común en `Registro.validar` (reutilizada por «Actualizar»), `FichasReserva` (un solo mapeo reserva→pantalla), `PanelInformacionReserva` (compartido por Entregar y Recibir), `GrupoCasilleros` (zona y lugar). |
| ¿Qué cosas NO hicieron por YAGNI? | Tipos/tamaños de casillero (todos son estándar), más patrones, capa de servicios por cada DAO, pool de conexiones, envío de correo. |
| ¿Cómo se guardan las contraseñas? | PBKDF2-HMAC-SHA256, 120 000 iteraciones y sal aleatoria por contraseña (`ServicioClaves`): la misma clave da hashes distintos. |

## 2. Flujo de estados de la reserva

![Flujo de estados](flujo-estados-reserva.png)

```mermaid
stateDiagram-v2
    [*] --> PENDIENTE: reservar
    PENDIENTE --> ACTIVA: entregar llave
    PENDIENTE --> CANCELADA: cancelar / no recogida (15 min)
    ACTIVA --> FINALIZADA: devolver llave a tiempo
    ACTIVA --> TIEMPO_CUMPLIDO: se cumple el plazo
    TIEMPO_CUMPLIDO --> FINALIZADA: devolver llave (atrasada)
    FINALIZADA --> [*]
    CANCELADA --> [*]
```

| Estado actual | entregarLlave | devolverLlave | cancelar | cumplirTiempo | expirarRecojo |
|---|---|---|---|---|---|
| PENDIENTE | → ACTIVA | ✗ | → CANCELADA | ✗ | → CANCELADA |
| ACTIVA | ✗ | → FINALIZADA | ✗ | → TIEMPO_CUMPLIDO | ✗ |
| TIEMPO_CUMPLIDO | ✗ | → FINALIZADA | ✗ | ✗ | ✗ |
| FINALIZADA | ✗ | ✗ | ✗ | ✗ | ✗ |
| CANCELADA | ✗ | ✗ | ✗ | ✗ | ✗ |

(✗ = lanza `OperacionNoPermitidaException`.)

## 3. Diagramas de clases (Mermaid)

### Factory Method
```mermaid
classDiagram
    class Registro {
        <<abstract>>
        -PersonaDAO dao
        +registrar(DatosPersona) Persona
        +validar(DatosPersona, Long) void
        +crearPersona(DatosPersona) Persona*
        #validarEspecifico(DatosPersona, boolean) void*
    }
    class RegistroAlumno {
        +crearPersona(DatosPersona) Alumno
    }
    class RegistroEmpleado {
        -ServicioClaves claves
        +crearPersona(DatosPersona) Empleado
    }
    class Persona {
        <<interface>>
        +getTipo() String*
    }
    class Alumno
    class Empleado
    Registro <|-- RegistroAlumno
    Registro <|-- RegistroEmpleado
    Persona <|-- Alumno
    Persona <|-- Empleado
    RegistroAlumno ..> Alumno : crea
    RegistroEmpleado ..> Empleado : crea
    Registro ..> Persona : produce
```

### Prototype
```mermaid
classDiagram
    class Casillero {
        -long zonaId
        -String codigo
        -EstadoCasillero estado
        +clone() Casillero
    }
    class EstadoCasillero {
        -Tipo tipo
        +copiar() EstadoCasillero
    }
    class InicializadorCasilleros {
        +crearSiFaltan() void
        +generarCasilleros(Zona) List~Casillero~
    }
    Casillero --> EstadoCasillero : copia profunda
    InicializadorCasilleros ..> Casillero : clona el prototipo
```

### Facade
```mermaid
classDiagram
    class ReservaFacade {
        +reservarCasillero(...) Reserva
        +ocuparCasillero(codigo) Reserva
        +liberarCasillero(codigo) Reserva
        +cancelarReserva(codigo) Reserva
        +actualizarVencimientos() void
    }
    class ControladorReservar
    class ControladorEntrega
    class ControladorRecepcion
    class AlumnoDAO
    class CasilleroDAO
    class ReservaDAO
    class UbicacionDAO
    class NotificadorReservas
    ControladorReservar --> ReservaFacade
    ControladorEntrega --> ReservaFacade
    ControladorRecepcion --> ReservaFacade
    ReservaFacade --> AlumnoDAO
    ReservaFacade --> CasilleroDAO
    ReservaFacade --> ReservaDAO
    ReservaFacade --> UbicacionDAO
    ReservaFacade --> NotificadorReservas
```

### Composite
```mermaid
classDiagram
    class ComponenteCasillero {
        <<interface>>
        +contarTotal() int
        +contarDisponibles() int
    }
    class Casillero {
        +contarTotal() int
        +contarDisponibles() int
    }
    class GrupoCasilleros~T~ {
        -List~T~ hijos
        +agregar(ComponenteCasillero) void
        +eliminar(ComponenteCasillero) void
        +contarTotal() int
        +contarDisponibles() int
    }
    class Zona
    class Lugar
    ComponenteCasillero <|.. Casillero : hoja
    ComponenteCasillero <|.. GrupoCasilleros : compuesto
    GrupoCasilleros <|-- Zona
    GrupoCasilleros <|-- Lugar
    GrupoCasilleros o-- ComponenteCasillero
```

### Observer
```mermaid
classDiagram
    class Sujeto {
        <<interface>>
        +agregar(Observador) void
        +eliminar(Observador) void
        +notificar() void
    }
    class NotificadorReservas {
        -List~Observador~ observadores
        +reservaCreada(Reserva) void
    }
    class Observador {
        <<interface>>
        +actualizar(Reserva) void
    }
    Sujeto <|.. NotificadorReservas
    class ControladorReservar
    class ObservadorBitacora
    class ReservaFacade
    Observador <|.. ControladorReservar
    Observador <|.. ObservadorBitacora
    NotificadorReservas o-- Observador
    ReservaFacade --> NotificadorReservas : notifica al crear
```

### State
```mermaid
classDiagram
    class Reserva {
        -EstadoReserva estado
        +entregarLlave() void
        +devolverLlave() void
        +cancelar() void
        +cumplirTiempo() void
        +expirarRecojo() void
        +actualizarPorTiempo(LocalDateTime) void
    }
    class EstadoReserva {
        <<interface>>
        +entregarLlave(Reserva) void
        +devolverLlave(Reserva) void
        +cancelar(Reserva) void
        +cumplirTiempo(Reserva) void
        +expirarRecojo(Reserva) void
        +actualizarPorTiempo(Reserva, LocalDateTime) void
        +nombre() String
    }
    class EstadoPendiente
    class EstadoActiva
    class EstadoTiempoCumplido
    class EstadoFinalizada
    class EstadoCancelada
    Reserva o-- EstadoReserva
    EstadoReserva <|.. EstadoPendiente
    EstadoReserva <|.. EstadoActiva
    EstadoReserva <|.. EstadoTiempoCumplido
    EstadoReserva <|.. EstadoFinalizada
    EstadoReserva <|.. EstadoCancelada
```

## 4. Capturas de la interfaz

Generadas ejecutando la interfaz real con datos de ejemplo (en `docs/capturas/`): login, inicio, reservar (filtro, selección y confirmación), entregar llave, recibir llave (dentro del tiempo y fuera del límite) y administración.
