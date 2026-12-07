package com.locker.controlador;

import com.locker.modelo.persona.UsuarioSistema;
import com.locker.modelo.reserva.ConsultaReservas;
import com.locker.modelo.reserva.Reserva;
import com.locker.servicio.Paginador;
import com.locker.servicio.ReservaFacade;
import com.locker.vista.Mensajes;
import com.locker.vista.PanelInicio;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class ControladorInicio implements ControladorModulo {

    static final int TAMANO_PAGINA = 10;
    private static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM HH:mm");

    private final PanelInicio vista;
    private final ReservaFacade facade;
    private final UsuarioSistema usuario;

    private ConsultaReservas consulta;
    private Paginador<Reserva> paginador = new Paginador<>(List.of(), TAMANO_PAGINA);
    private int paginaActual = 1;

    public ControladorInicio(PanelInicio vista, ReservaFacade facade, UsuarioSistema usuario) {
        this.vista = vista;
        this.facade = facade;
        this.usuario = usuario;
        this.consulta = vista.leerConsulta();
        vista.setAlBuscar(this::buscar);
        vista.setAlCambiarTipo(this::buscar);
        vista.setAlIrAPagina(this::irAPagina);
    }

    @Override
    public void alMostrar() {
        Mensajes.proteger(vista, () -> {
            vista.setBienvenida(usuario.getNombres());
            vista.setFecha(LocalDate.now());
            vista.mostrarTotales(facade.contarPendientes(), facade.contarActivas(), facade.contarAtrasadas());
            consultar(paginaActual);
        });
    }

    private void buscar() {
        Mensajes.proteger(vista, () -> {
            consulta = vista.leerConsulta();
            consultar(1);
        });
    }

    private void irAPagina(int pagina) {
        mostrar(pagina);
    }

    private void consultar(int pagina) {
        paginador = new Paginador<>(facade.listarReservas(consulta), TAMANO_PAGINA);
        mostrar(pagina);
    }

    private void mostrar(int pagina) {
        paginaActual = paginador.ajustar(pagina);
        List<String[]> filas = new ArrayList<>();
        int numero = paginador.primerIndice(paginaActual);
        for (Reserva reserva : paginador.pagina(paginaActual)) {
            filas.add(fila(++numero, reserva));
        }
        vista.mostrarPagina(consulta.tipo().titulo(), filas, paginaActual, paginador.totalPaginas());
    }

    private String textoHora(Reserva reserva) {
        return reserva.getInicio().format(consulta.tipo().soloDelDia() ? FichasReserva.HORA : FECHA_HORA);
    }

    private String[] fila(int numero, Reserva reserva) {
        return new String[]{
                String.valueOf(numero),
                textoHora(reserva),
                FichasReserva.duracion(reserva.getDias()),
                reserva.getAlumno().getNombreCompleto(),
                reserva.getCasillero().getCodigo(),
                reserva.getEstado().nombre()};
    }
}
