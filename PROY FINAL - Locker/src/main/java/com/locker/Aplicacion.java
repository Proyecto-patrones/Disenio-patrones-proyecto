package com.locker;

import com.locker.config.Configuracion;
import com.locker.config.ConexionBD;
import com.locker.controlador.ControladorAdministracion;
import com.locker.controlador.ControladorEntrega;
import com.locker.controlador.ControladorInicio;
import com.locker.controlador.ControladorLogin;
import com.locker.controlador.ControladorModulo;
import com.locker.controlador.ControladorPrincipal;
import com.locker.controlador.ControladorRecepcion;
import com.locker.controlador.ControladorReservar;
import com.locker.correo.EnviadorCorreo;
import com.locker.correo.EnviadorCorreoJakarta;
import com.locker.correo.EnviadorCorreoSimulado;
import com.locker.dao.AlumnoDAO;
import com.locker.dao.CasilleroDAO;
import com.locker.dao.EmpleadoDAO;
import com.locker.dao.ReservaDAO;
import com.locker.dao.UbicacionDAO;
import com.locker.dao.mysql.AlumnoDAOMySQL;
import com.locker.dao.mysql.CasilleroDAOMySQL;
import com.locker.dao.mysql.EmpleadoDAOMySQL;
import com.locker.dao.mysql.ReservaDAOMySQL;
import com.locker.dao.mysql.UbicacionDAOMySQL;
import com.locker.excepcion.AccesoDatosException;
import com.locker.excepcion.NegocioException;
import com.locker.modelo.notificacion.NotificadorReservas;
import com.locker.modelo.persona.DatosPersona;
import com.locker.modelo.persona.UsuarioSistema;
import com.locker.modelo.persona.Rol;
import com.locker.modelo.registro.Registro;
import com.locker.modelo.registro.RegistroAdministrador;
import com.locker.modelo.registro.RegistroEmpleado;
import com.locker.servicio.InicializadorAdministrador;
import com.locker.servicio.InicializadorCasilleros;
import com.locker.servicio.ReservaFacade;
import com.locker.servicio.ServicioAutenticacion;
import com.locker.servicio.ServicioClaves;
import com.locker.servicio.ServicioEmpleados;
import com.locker.vista.Mensajes;
import com.locker.vista.Modulo;
import com.locker.vista.PanelAdministracion;
import com.locker.vista.PanelEntregarLlave;
import com.locker.vista.PanelInicio;
import com.locker.vista.PanelRecibirLlave;
import com.locker.vista.PanelReservar;
import com.locker.vista.VentanaLogin;
import com.locker.vista.VentanaPrincipal;
import com.locker.vista.componentes.Estilo;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// aqui se crean y se conectan todas las clases
public class Aplicacion {

    private final ServicioAutenticacion autenticacion;
    private final ServicioEmpleados servicioEmpleados;
    private final ReservaFacade facade;

    private Aplicacion(Configuracion config) {
        ConexionBD conexion = new ConexionBD(config.obtener("db.url"), config.obtener("db.usuario"), config.obtener("db.clave"));

        AlumnoDAO alumnoDAO = new AlumnoDAOMySQL(conexion);
        EmpleadoDAO empleadoDAO = new EmpleadoDAOMySQL(conexion);
        CasilleroDAO casilleroDAO = new CasilleroDAOMySQL(conexion);
        ReservaDAO reservaDAO = new ReservaDAOMySQL(conexion);
        UbicacionDAO ubicacionDAO = new UbicacionDAOMySQL(conexion);

        ServicioClaves claves = new ServicioClaves();
        RegistroEmpleado registroEmpleado = new RegistroEmpleado(empleadoDAO, claves);
        RegistroAdministrador registroAdministrador = new RegistroAdministrador(empleadoDAO, claves);
        NotificadorReservas notificador = new NotificadorReservas();
        EnviadorCorreo enviador = crearEnviadorCorreo(config);
        facade = new ReservaFacade(alumnoDAO, casilleroDAO, reservaDAO, ubicacionDAO, notificador,
                enviador, crearHiloDeEnvio());
        autenticacion = new ServicioAutenticacion(empleadoDAO, claves);
        Map<Rol, Registro> registros = new EnumMap<>(Rol.class);
        registros.put(Rol.EMPLEADO, registroEmpleado);
        registros.put(Rol.ADMINISTRADOR, registroAdministrador);
        servicioEmpleados = new ServicioEmpleados(empleadoDAO, reservaDAO, registros);

        new InicializadorCasilleros(ubicacionDAO, casilleroDAO).crearSiFaltan();
        new InicializadorAdministrador(empleadoDAO, registroAdministrador, datosAdministrador(config)).crearSiNoExiste();
    }

    // correo real solo si mail.activo=true y la configuración está completa; si no, el simulado (consola)
    private static EnviadorCorreo crearEnviadorCorreo(Configuracion config) {
        boolean activo = "true".equalsIgnoreCase(config.obtener("mail.activo"));
        String host = config.obtener("mail.host");
        String usuario = config.obtener("mail.usuario");
        String clave = config.obtener("mail.clave");
        String remitente = config.obtener("mail.remitente");
        int puerto = leerPuerto(config.obtener("mail.puerto"));
        if (!activo || host.isEmpty() || usuario.isEmpty() || clave.isEmpty() || remitente.isEmpty() || puerto <= 0) {
            System.out.println("Correo: modo simulado (los correos solo se imprimen en consola).");
            return new EnviadorCorreoSimulado();
        }
        System.out.println("Correo: envío real activado con el servidor " + host + ".");
        return new EnviadorCorreoJakarta(host, puerto, usuario, clave, remitente);
    }

    private static int leerPuerto(String texto) {
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            return 587;
        }
    }

    // un solo hilo: los correos salen en orden y la ventana no se congela. Es daemon para no impedir que el programa cierre
    private static ExecutorService crearHiloDeEnvio() {
        return Executors.newSingleThreadExecutor(tarea -> {
            Thread hilo = new Thread(tarea, "envio-correo");
            hilo.setDaemon(true);
            return hilo;
        });
    }

    private static DatosPersona datosAdministrador(Configuracion config) {
        DatosPersona datos = new DatosPersona();
        datos.dni = config.obtener("admin.dni");
        datos.nombres = config.obtener("admin.nombres");
        datos.apellidos = config.obtener("admin.apellidos");
        datos.telefono = config.obtener("admin.telefono");
        datos.clave = config.obtener("admin.clave");
        datos.rol = Rol.ADMINISTRADOR;
        return datos;
    }

    private void mostrarLogin() {
        VentanaLogin ventana = new VentanaLogin();
        new ControladorLogin(ventana, autenticacion, empleado -> {
            ventana.dispose();
            abrirSistema(empleado);
        });
        ventana.setVisible(true);
    }

    private void abrirSistema(UsuarioSistema usuario) {
        VentanaPrincipal ventana = new VentanaPrincipal(usuario.esAdministrador());
        PanelInicio inicio = new PanelInicio();
        PanelReservar reservar = new PanelReservar();
        PanelEntregarLlave entregar = new PanelEntregarLlave();
        PanelRecibirLlave recibir = new PanelRecibirLlave();
        ventana.agregarModulo(Modulo.INICIO, inicio);
        ventana.agregarModulo(Modulo.RESERVAR, reservar);
        ventana.agregarModulo(Modulo.ENTREGAR_LLAVE, entregar);
        ventana.agregarModulo(Modulo.RECIBIR_LLAVE, recibir);

        ControladorReservar controladorReservar = new ControladorReservar(reservar, facade, usuario);
        ControladorRecepcion controladorRecepcion = new ControladorRecepcion(recibir, facade);
        facade.setEscuchaEnvio(controladorReservar);

        Map<Modulo, ControladorModulo> modulos = new EnumMap<>(Modulo.class);
        modulos.put(Modulo.INICIO, new ControladorInicio(inicio, facade, usuario));
        modulos.put(Modulo.RESERVAR, controladorReservar);
        modulos.put(Modulo.ENTREGAR_LLAVE, new ControladorEntrega(entregar, facade));
        modulos.put(Modulo.RECIBIR_LLAVE, controladorRecepcion);
        if (usuario.esAdministrador()) {
            PanelAdministracion administracion = new PanelAdministracion();
            ventana.agregarModulo(Modulo.ADMINISTRACION, administracion);
            modulos.put(Modulo.ADMINISTRACION, new ControladorAdministracion(administracion, servicioEmpleados, usuario));
        }

        ControladorPrincipal principal = new ControladorPrincipal(ventana, modulos, facade, () -> {
            controladorRecepcion.detener();
            ventana.dispose();
            mostrarLogin();
        });
        ventana.setVisible(true);
        principal.iniciar();
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
        }
        Estilo.aplicarFuenteGlobal();
        Path archivo = Path.of(args.length > 0 ? args[0] : "config.properties");
        Aplicacion aplicacion;
        try {
            aplicacion = new Aplicacion(new Configuracion(archivo));
        } catch (NegocioException | AccesoDatosException e) {
            Mensajes.error(null, e.getMessage());
            System.exit(1);
            return;
        }
        SwingUtilities.invokeLater(aplicacion::mostrarLogin);
    }
}
