package cl.aves.observaciones.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class MotivoEliminacion {
    @NotBlank(message = "El motivo es obligatorio.")
    @Size(min = 5, max = 200, message = "El motivo debe tener entre 5 y 200 caracteres.")
    private String motivo;

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo == null ? null : motivo.trim();
    }
}