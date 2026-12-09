package cl.aves.observaciones.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "registro")
public class Registro {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "ruta_archivo", nullable = false, length = 300)
    private String rutaArchivo;

    @Column(name = "nombre_archivo", nullable = false, length = 300)
    private String nombreArchivo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "avistamiento_id", nullable = false)
    private Avistamiento avistamiento;

    @Column(nullable = false)
    private boolean eliminado;

    protected Registro() {
    }

    public Integer getId() {
        return id;
    }

    public String getNombreArchivo() {
        return nombreArchivo;
    }

    public Avistamiento getAvistamiento() {
        return avistamiento;
    }

    public boolean isEliminado() {
        return eliminado;
    }

    public void marcarEliminado() {
        eliminado = true;
    }

    public boolean isVideo() {
        String archivo = nombreArchivo.toLowerCase(java.util.Locale.ROOT);
        return archivo.endsWith(".mp4") || archivo.endsWith(".mov")
                || archivo.endsWith(".avi") || archivo.endsWith(".webm");
    }
}