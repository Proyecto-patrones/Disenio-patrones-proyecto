package com.safelocker.vista;

import com.safelocker.modelo.persona.DatosPersona;
import com.safelocker.modelo.persona.Empleado;
import com.safelocker.modelo.persona.EstadoPersona;
import com.safelocker.modelo.persona.Rol;
import com.safelocker.vista.componentes.BotonColor;
import com.safelocker.vista.componentes.CampoTexto;
import com.safelocker.vista.componentes.Estilo;
import com.safelocker.vista.componentes.SelectorFecha;
import com.safelocker.vista.componentes.TablaEstilo;
import com.safelocker.vista.componentes.Tarjeta;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.util.List;

/** Módulo Administración (solo ADMINISTRADOR): lista y formulario de empleados. */
public class PanelAdministracion extends JPanel {

    private final JLabel usuario = Estilo.conFuente(new JLabel(""), Estilo.negrita(12.5f), Estilo.AZUL_TITULO);
    private final DefaultTableModel modelo = new DefaultTableModel(
            new String[]{"ID", "DNI", "Nombres", "Apellidos", "Rol", "Estado"}, 0) {
        @Override
        public boolean isCellEditable(int fila, int columna) { return false; }
    };
    private final JTable tabla = new JTable(modelo);
    private final JTextField dni = CampoTexto.texto(null);
    private final JTextField nombres = CampoTexto.texto(null);
    private final JTextField apellidos = CampoTexto.texto(null);
    private final JTextField telefono = CampoTexto.texto(null);
    private final JPasswordField clave = CampoTexto.clave(null);
    private final JComboBox<Rol> rol = new JComboBox<>(Rol.values());
    private final JComboBox<EstadoPersona> estado = new JComboBox<>(new EstadoPersona[]{EstadoPersona.ACTIVO, EstadoPersona.INACTIVO});
    private final BotonColor registrar = new BotonColor("Registrar", new Color(0x6F52D8));
    private final BotonColor limpiar = new BotonColor("Limpiar", Estilo.GRIS_BOTON);
    private final BotonColor eliminar = new BotonColor("Eliminar", Estilo.ROJO);
    private final BotonColor actualizar = new BotonColor("Actualizar", Estilo.GRIS_BOTON);
    private final JLabel ayudaClave = Estilo.conFuente(new JLabel(" "), Estilo.fuente(11f), Estilo.TEXTO_SUAVE);
    private List<Empleado> empleados = List.of();

    public PanelAdministracion() {
        super(new BorderLayout(0, 14));
        setBackground(Estilo.FONDO);
        setBorder(BorderFactory.createEmptyBorder(24, 30, 24, 30));

        JPanel cabecera = new JPanel(new BorderLayout());
        cabecera.setOpaque(false);
        cabecera.add(Estilo.conFuente(new JLabel("Gestión de empleados"), Estilo.negrita(24f), Estilo.AZUL_TITULO), BorderLayout.WEST);
        JPanel datos = new JPanel(new FlowLayout(FlowLayout.RIGHT, 24, 6));
        datos.setOpaque(false);
        datos.add(Estilo.conFuente(new JLabel("Fecha:  " + LocalDate.now().format(SelectorFecha.FORMATO)),
                Estilo.negrita(12.5f), Estilo.AZUL_TITULO));
        datos.add(usuario);
        cabecera.add(datos, BorderLayout.EAST);
        add(cabecera, BorderLayout.NORTH);

        JPanel cuerpo = new JPanel(new GridBagLayout());
        cuerpo.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;
        c.weighty = 1;
        c.gridx = 0;
        c.weightx = 0.64;
        c.insets = new Insets(0, 0, 0, 16);
        cuerpo.add(panelLista(), c);
        c.gridx = 1;
        c.weightx = 0.36;
        c.insets = new Insets(0, 0, 0, 0);
        cuerpo.add(panelFormulario(), c);
        add(cuerpo, BorderLayout.CENTER);

        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabla.getSelectedRow() >= 0) {
                cargarFormulario(empleados.get(tabla.convertRowIndexToModel(tabla.getSelectedRow())));
            }
        });
    }

    private Tarjeta panelLista() {
        Tarjeta tarjeta = new Tarjeta(new BorderLayout(0, 10), 14);
        tarjeta.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        tarjeta.add(Estilo.conFuente(new JLabel("Lista de empleados"), Estilo.negrita(15f), Estilo.AZUL_TITULO), BorderLayout.NORTH);
        TablaEstilo.aplicar(tabla);
        tabla.setRowHeight(32);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        int[] anchos = {40, 90, 130, 140, 130, 80};
        for (int i = 0; i < anchos.length; i++) {
            tabla.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        }
        JScrollPane desplazamiento = new JScrollPane(tabla);
        desplazamiento.setBorder(BorderFactory.createLineBorder(new Color(0xD3DAEA)));
        desplazamiento.getViewport().setBackground(Color.WHITE);
        tarjeta.add(desplazamiento, BorderLayout.CENTER);
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        botones.setOpaque(false);
        botones.add(eliminar);
        botones.add(actualizar);
        tarjeta.add(botones, BorderLayout.SOUTH);
        return tarjeta;
    }

    private Tarjeta panelFormulario() {
        Tarjeta tarjeta = new Tarjeta(new BorderLayout(0, 12), 14);
        tarjeta.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        tarjeta.add(Estilo.conFuente(new JLabel("Datos del empleado"), Estilo.negrita(15f), Estilo.AZUL_TITULO), BorderLayout.NORTH);

        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setOpaque(false);
        rol.setFont(Estilo.fuente(13f));
        estado.setFont(Estilo.fuente(13f));
        agregarFila(formulario, 0, "DNI:", dni);
        agregarFila(formulario, 1, "Nombres:", nombres);
        agregarFila(formulario, 2, "Apellidos:", apellidos);
        agregarFila(formulario, 3, "Teléfono:", telefono);
        agregarFila(formulario, 4, "Contraseña:", clave);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 1;
        c.gridy = 5;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(0, 0, 8, 0);
        formulario.add(ayudaClave, c);
        agregarFila(formulario, 6, "Rol:", rol);
        agregarFila(formulario, 7, "Estado:", estado);
        JPanel contenedor = new JPanel(new BorderLayout());
        contenedor.setOpaque(false);
        contenedor.add(formulario, BorderLayout.NORTH);
        tarjeta.add(contenedor, BorderLayout.CENTER);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        botones.setOpaque(false);
        botones.add(registrar);
        botones.add(limpiar);
        tarjeta.add(botones, BorderLayout.SOUTH);
        limpiarFormulario();
        return tarjeta;
    }

    private void agregarFila(JPanel panel, int fila, String titulo, java.awt.Component campo) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = fila;
        c.gridx = 0;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(0, 0, 10, 12);
        panel.add(Estilo.conFuente(new JLabel(titulo), Estilo.negrita(12.5f), Estilo.AZUL_TITULO), c);
        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(0, 0, 10, 0);
        panel.add(campo, c);
    }

    // ------------------------------------------------------------------ API para el controlador

    public void setUsuario(String nombreCompleto) {
        usuario.setText("Administrador(a): " + nombreCompleto);
    }

    public void mostrarEmpleados(List<Empleado> lista) {
        this.empleados = lista;
        modelo.setRowCount(0);
        for (Empleado e : lista) {
            modelo.addRow(new Object[]{e.getId(), e.getDni(), e.getNombres(), e.getApellidos(),
                    e.getRol().name(), e.getEstado().name()});
        }
    }

    /** Lee el formulario como datos crudos; la validación la hace el Registro. */
    public DatosPersona leerFormulario() {
        DatosPersona datos = new DatosPersona();
        datos.dni = dni.getText();
        datos.nombres = nombres.getText();
        datos.apellidos = apellidos.getText();
        datos.telefono = telefono.getText();
        datos.clave = new String(clave.getPassword());
        datos.rol = (Rol) rol.getSelectedItem();
        datos.estado = (EstadoPersona) estado.getSelectedItem();
        return datos;
    }

    /** Id del empleado seleccionado en la tabla, o -1 si no hay selección. */
    public long getIdSeleccionado() {
        int fila = tabla.getSelectedRow();
        return fila < 0 ? -1 : empleados.get(tabla.convertRowIndexToModel(fila)).getId();
    }

    /** Carga el empleado en el formulario; la contraseña nunca se vuelve a mostrar. */
    private void cargarFormulario(Empleado e) {
        dni.setText(e.getDni());
        nombres.setText(e.getNombres());
        apellidos.setText(e.getApellidos());
        telefono.setText(e.getTelefono());
        clave.setText("");
        rol.setSelectedItem(e.getRol());
        estado.setSelectedItem(e.getEstado() == EstadoPersona.ACTIVO ? EstadoPersona.ACTIVO : EstadoPersona.INACTIVO);
        ayudaClave.setText("Déjala vacía para conservar la contraseña actual.");
    }

    public void limpiarFormulario() {
        tabla.clearSelection();
        dni.setText("");
        nombres.setText("");
        apellidos.setText("");
        telefono.setText("");
        clave.setText("");
        rol.setSelectedItem(Rol.ADMINISTRADOR);
        estado.setSelectedItem(EstadoPersona.ACTIVO);
        ayudaClave.setText("Mínimo 8 caracteres (obligatoria al registrar).");
    }

    public void setAlRegistrar(Runnable accion) { registrar.addActionListener(e -> accion.run()); }

    public void setAlLimpiar(Runnable accion) { limpiar.addActionListener(e -> accion.run()); }

    public void setAlActualizar(Runnable accion) { actualizar.addActionListener(e -> accion.run()); }

    public void setAlEliminar(Runnable accion) { eliminar.addActionListener(e -> accion.run()); }
}
