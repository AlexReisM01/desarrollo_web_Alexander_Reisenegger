package cl.aves.observaciones.service;

import cl.aves.observaciones.model.Log;
import cl.aves.observaciones.repository.LogRepository;
import cl.aves.observaciones.repository.RegistroRepository;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegistroService {
    private final RegistroRepository registroRepository;
    private final LogRepository logRepository;

    public RegistroService(RegistroRepository registroRepository, LogRepository logRepository) {
        this.registroRepository = registroRepository;
        this.logRepository = logRepository;
    }

    @Transactional(readOnly = true)
    public List<RegistroAdminItem> listarVigentes() {
        return registroRepository.buscarVigentesOrdenados().stream()
                .map(RegistroAdminItem::desde)
                .toList();
    }

    @Transactional
    public void eliminar(Integer id, String motivo) {
        var registro = registroRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("No existe el registro solicitado."));
        if (!registro.isEliminado()) {
            registro.marcarEliminado();
            logRepository.save(new Log("eliminado registro " + id + " por usuario admin, motivo: " + motivo));
        }
    }

    @Transactional(readOnly = true)
    public List<Log> listarLogs() {
        return logRepository.findAllByOrderByFechaDescIdDesc();
    }

    @Transactional(readOnly = true)
    public long contarVigentes() {
        return registroRepository.countByEliminadoFalse();
    }

    @Transactional(readOnly = true)
    public long contarEliminados() {
        return registroRepository.countByEliminadoTrue();
    }
}