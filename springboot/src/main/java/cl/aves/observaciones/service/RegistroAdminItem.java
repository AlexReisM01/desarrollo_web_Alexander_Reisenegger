package cl.aves.observaciones.service;

import cl.aves.observaciones.model.Registro;
import java.time.format.DateTimeFormatter;

public record RegistroAdminItem(
        Integer id,
        String nombreArchivo,
        String fechaHora,
        String comuna,
        String email,
        boolean video) {
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    public static RegistroAdminItem desde(Registro registro) {
        var avistamiento = registro.getAvistamiento();
        var voluntario = avistamiento.getVoluntario();
        return new RegistroAdminItem(
                registro.getId(),
                registro.getNombreArchivo(),
                avistamiento.getFechaHora().format(FORMATO_FECHA),
                voluntario.getComuna().getNombre(),
                voluntario.getEmail(),
                registro.isVideo());
    }
}