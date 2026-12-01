package com.safelocker;

import com.safelocker.config.Configuracion;
import com.safelocker.config.ConexionBD;
import com.safelocker.controlador.ControladorAdministracion;
import com.safelocker.controlador.ControladorEntrega;
import com.safelocker.controlador.ControladorInicio;
import com.safelocker.controlador.ControladorLogin;
import com.safelocker.controlador.ControladorModulo;
import com.safelocker.controlador.ControladorPrincipal;
import com.safelocker.controlador.ControladorRecepcion;
import com.safelocker.controlador.ControladorReservar;
import com.safelocker.dao.AlumnoDAO;
import com.safelocker.dao.CasilleroDAO;
import com.safelocker.dao.EmpleadoDAO;
import com.safelocker.dao.ReservaDAO;
import com.safelocker.dao.UbicacionDAO;
import com.safelocker.dao.mysql.AlumnoDAOMySQL;
import com.safelocker.dao.mysql.CasilleroDAOMySQL;
import com.safelocker.dao.mysql.EmpleadoDAOMySQL;
import com.safelocker.dao.mysql.ReservaDAOMySQL;
import com.safelocker.dao.mysql.UbicacionDAOMySQL;
import com.safelocker.excepcion.AccesoDatosException;
import com.safelocker.excepcion.NegocioException;
import com.safelocker.modelo.notificacion.NotificadorReservas;
import com.safelocker.modelo.notificacion.ObservadorBitacora;
import com.safelocker.modelo.persona.DatosPersona;
import com.safelocker.modelo.persona.Empleado;
import com.safelocker.modelo.persona.Rol;
import com.safelocker.modelo.registro.RegistroEmpleado;
import com.safelocker.servicio.InicializadorAdministrador;
import com.safelocker.servicio.InicializadorCasilleros;
import com.safelocker.servicio.ReservaFacade;
import com.safelocker.servicio.ServicioAutenticacion;
import com.safelocker.servicio.ServicioClaves;
import com.safelocker.servicio.ServicioEmpleados;
import com.safelocker.vista.Mensajes;
import com.safelocker.vista.Modulo;
import com.safelocker.vista.PanelAdministracion;
import com.safelocker.vista.PanelEntregarLlave;
import com.safelocker.vista.PanelInicio;
import com.safelocker.vista.PanelRecibirLlave;
import com.safelocker.vista.PanelReservar;
import com.safelocker.vista.VentanaLogin;
import com.safelocker.vista.VentanaPrincipal;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.Map;

/**
 * RAÍZ DE COMPOSICIÓN: aquí (y solo aquí) se crean y conectan todas las dependencias a mano
 * y se las pasa a quien las necesita (DIP). No hay Singleton ni framework de inyección.
 */
public class Aplicacion {

    private final ServicioAutenticacion autenticacion;
    private final ServicioEmpleados servicioEmpleados;
    private final ReservaFacade facade;
    private final NotificadorReservas notificador;

    private Aplicacion(Configuracion config) {
        ConexionBD conexion = new ConexionBD(config.obtener("db.url"), config.obtener("db.usuario"), config.obtener("db.clave"));

        // Capa de datos (solo los DAO escriben SQL)
        AlumnoDAO alumnoDAO = new AlumnoDAOMySQL(conexion);
        EmpleadoDAO empleadoDAO = new EmpleadoDAOMySQL(conexion);
        CasilleroDAO casilleroDAO = new CasilleroDAOMySQL(conexion);
        ReservaDAO reservaDAO = new ReservaDAOMySQL(conexion);
        UbicacionDAO ubicacionDAO = new UbicacionDAOMySQL(conexion);

        // Servicios y patrones
        ServicioClaves claves = new ServicioClaves();
        RegistroEmpleado registroEmpleado = new RegistroEmpleado(empleadoDAO, claves);
        notificador = new NotificadorReservas();
        notificador.agregar(new ObservadorBitacora());
        facade = new ReservaFacade(alumnoDAO, casilleroDAO, reservaDAO, ubicacionDAO, notificador);
        autenticacion = new ServicioAutenticacion(empleadoDAO, claves);
        servicioEmpleados = new ServicioEmpleados(empleadoDAO, reservaDAO, registroEmpleado, claves);

        // Datos iniciales que no viven en el SQL: casilleros (Prototype) y primer administrador (Factory Method)
        new InicializadorCasilleros(ubicacionDAO, casilleroDAO).crearSiFaltan();
        new InicializadorAdministrador(empleadoDAO, registroEmpleado, datosAdministrador(config)).crearSiNoExiste();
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

    /** Arma las pantallas y controladores de la sesión del empleado que ingresó. */
    private void abrirSistema(Empleado usuario) {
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
        notificador.agregar(controladorReservar);   // Observer: se entera de cada reserva exitosa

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
            notificador.eliminar(controladorReservar);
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
            // Si no se puede, se usa el aspecto por defecto de Swing
        }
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
