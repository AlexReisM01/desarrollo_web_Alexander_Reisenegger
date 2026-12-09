package cl.aves.observaciones.web;

import cl.aves.observaciones.service.RegistroService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class Tarea5Controller {
    private final RegistroService registroService;

    public Tarea5Controller(RegistroService registroService) {
        this.registroService = registroService;
    }

    @GetMapping({"/admin-registros", "/admin-registros/"})
    public String adminRegistros(Model model) {
        cargarRegistros(model);
        if (!model.containsAttribute("motivoEliminacion")) {
            model.addAttribute("motivoEliminacion", new MotivoEliminacion());
        }
        return "admin-registros";
    }

    @PostMapping("/admin-registros/eliminar")
    public String eliminarRegistro(
            @RequestParam Integer id,
            @Valid @ModelAttribute("motivoEliminacion") MotivoEliminacion formulario,
            BindingResult resultado,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (resultado.hasErrors()) {
            cargarRegistros(model);
            return "admin-registros";
        }
        registroService.eliminar(id, formulario.getMotivo().trim());
        redirectAttributes.addFlashAttribute("mensajeExito", "El registro fue marcado como eliminado.");
        return "redirect:/admin-registros";
    }

    @GetMapping("/mensajes-log")
    public String mensajesLog(Model model) {
        model.addAttribute("logs", registroService.listarLogs());
        return "mensajes-log";
    }

    @GetMapping("/estadisticas-registros")
    public String estadisticasRegistros(Model model) {
        model.addAttribute("vigentes", registroService.contarVigentes());
        model.addAttribute("eliminados", registroService.contarEliminados());
        return "estadisticas-registros";
    }

    private void cargarRegistros(Model model) {
        model.addAttribute("registros", registroService.listarVigentes());
    }
}