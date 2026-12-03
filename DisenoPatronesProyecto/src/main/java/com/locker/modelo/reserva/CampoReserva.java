package com.locker.modelo.reserva;

import java.text.Collator;
import java.text.Normalizer;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;

public enum CampoReserva {

    HORA("Hora", r -> r.getInicio().format(DateTimeFormatter.ofPattern("HH:mm")), Comparator.comparing(Reserva::getInicio)),
    ESTUDIANTE("Estudiante", r -> r.getAlumno().getNombreCompleto() + " " + r.getAlumno().getCodigoEstudiante(),
            porTexto(r -> r.getAlumno().getNombreCompleto())),
    CASILLERO("Casillero", r -> r.getCasillero().getCodigo(), porTexto(r -> r.getCasillero().getCodigo())),
    ESTADO("Estado", r -> r.getEstado().nombre().replace('_', ' '), null);

    private static final Collator COLATOR = Collator.getInstance(Locale.forLanguageTag("es"));

    private final String etiqueta;
    private final Function<Reserva, String> texto;
    private final Comparator<Reserva> orden;

    CampoReserva(String etiqueta, Function<Reserva, String> texto, Comparator<Reserva> orden) {
        this.etiqueta = etiqueta;
        this.texto = texto;
        this.orden = orden;
    }

    private static Comparator<Reserva> porTexto(Function<Reserva, String> extractor) {
        return (a, b) -> COLATOR.compare(extractor.apply(a), extractor.apply(b));
    }

    public boolean coincide(Reserva reserva, String buscado) {
        return normalizar(texto.apply(reserva)).contains(normalizar(buscado));
    }

    public boolean esOrdenable() {
        return orden != null;
    }

    public static List<CampoReserva> ordenables() {
        return Arrays.stream(values()).filter(CampoReserva::esOrdenable).toList();
    }

    public Comparator<Reserva> orden() {
        if (orden == null) {
            throw new IllegalStateException("No se puede ordenar por " + etiqueta + ".");
        }
        return orden.thenComparing(Reserva::getInicio);
    }

    static String normalizar(String texto) {
        String sinTildes = Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return sinTildes.trim().toLowerCase(Locale.ROOT);
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
