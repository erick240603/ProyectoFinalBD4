package mx.edu.itses.yabe.dbiv.controller;

import lombok.RequiredArgsConstructor;
import mx.edu.itses.yabe.dbiv.dto.EmpleadoCatalogoDTO;
import mx.edu.itses.yabe.dbiv.model.Empleado;
import mx.edu.itses.yabe.dbiv.service.EmpleadoService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/empleados")
@RequiredArgsConstructor
public class EmpleadosController {

    private final EmpleadoService empleadoService;

    @GetMapping
    public String listarEmpleados(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "8") int size,
            @RequestParam(required = false) String txtBuscar,
            Model model) {

        Page<EmpleadoCatalogoDTO> pagina = empleadoService.listarPaginado(txtBuscar, PageRequest.of(page, size));
        model.addAttribute("empleados", pagina.getContent());
        model.addAttribute("pagina", pagina);
        model.addAttribute("txtBuscar", txtBuscar);
        return "empleados/index";
    }

    @GetMapping("/modificar/{id}")
    @ResponseBody
    public ResponseEntity<Empleado> obtenerParaModificar(@PathVariable String id) {
        return empleadoService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/guardar")
    public String guardarEmpleado(
            @ModelAttribute Empleado empleado,
            @RequestParam(defaultValue = "false") boolean modoEdicion,
            RedirectAttributes flash) {
        try {
            if (!modoEdicion) {
                empleado.setId(null);
            }
            empleadoService.guardar(empleado);
            flash.addFlashAttribute("mensajeExito",
                    modoEdicion ? "Datos del empleado actualizados." : "Empleado registrado con éxito.");
        } catch (Exception e) {
            flash.addFlashAttribute("mensajeError", "Error al guardar empleado (teléfono duplicado): " + e.getMessage());
        }
        return "redirect:/empleados";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminarEmpleado(@PathVariable String id, RedirectAttributes flash) {
        empleadoService.eliminarLogico(id);
        flash.addFlashAttribute("mensajeExito", "Empleado desactivado de la plantilla.");
        return "redirect:/empleados";
    }
}