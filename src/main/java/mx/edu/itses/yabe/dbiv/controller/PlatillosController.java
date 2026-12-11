package mx.edu.itses.yabe.dbiv.controller;

import lombok.RequiredArgsConstructor;
import mx.edu.itses.yabe.dbiv.dto.PlatilloCatalogoDTO;
import mx.edu.itses.yabe.dbiv.model.Platillo;
import mx.edu.itses.yabe.dbiv.service.IngredienteService;
import mx.edu.itses.yabe.dbiv.service.PlatilloService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/platillos")
@RequiredArgsConstructor
public class PlatillosController {

    private final PlatilloService platilloService;
    private final IngredienteService ingredienteService;

    @GetMapping
    public String listarPlatillos(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "6") int size,
            @RequestParam(required = false) String txtBuscar,
            Model model) {

        Page<PlatilloCatalogoDTO> pagina = platilloService.listarPaginado(txtBuscar, PageRequest.of(page, size));
        model.addAttribute("platillos", pagina.getContent());
        model.addAttribute("pagina", pagina);
        model.addAttribute("txtBuscar", txtBuscar);
        model.addAttribute("platilloForm", new Platillo());
        return "platillos/index";
    }

    @GetMapping("/modificar/{id}")
    @ResponseBody
    public ResponseEntity<Platillo> obtenerParaModificar(@PathVariable String id) {
        return platilloService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/guardar")
    public String guardarPlatillo(
            @ModelAttribute Platillo platillo,
            @RequestParam(defaultValue = "false") boolean modoEdicion,
            RedirectAttributes flash) {
        try {
            if (!modoEdicion) {
                platillo.setId(null);
            }
            platilloService.guardar(platillo);
            flash.addFlashAttribute("mensajeExito",
                    modoEdicion ? "Platillo actualizado correctamente." : "Nuevo platillo registrado en el catálogo.");
        } catch (Exception e) {
            flash.addFlashAttribute("mensajeError", "Error al guardar el platillo: " + e.getMessage());
        }
        return "redirect:/platillos";
    }

    @GetMapping("/ver/{id}")
    public String verDetalle(@PathVariable String id, Model model, RedirectAttributes flash) {
        return platilloService.buscarPorId(id)
                .map(platillo -> {
                    model.addAttribute("platillo", platillo);
                    model.addAttribute("catalogoIngredientes", ingredienteService.listarTodosActivos());
                    return "platillos/ver/detalle";
                })
                .orElseGet(() -> {
                    flash.addFlashAttribute("mensajeError", "El platillo solicitado no existe.");
                    return "redirect:/platillos";
                });
    }

    @PostMapping("/ver/{id}/ingrediente")
    public String agregarIngrediente(
            @PathVariable String id,
            @RequestParam String nombreIngrediente,
            @RequestParam Integer cantidad,
            RedirectAttributes flash) {
        platilloService.agregarIngredienteAPlatillo(id, nombreIngrediente, cantidad);
        flash.addFlashAttribute("mensajeExito", "Insumo agregado a la receta del platillo.");
        return "redirect:/platillos/ver/" + id;
    }

    @PostMapping("/ver/{id}/comentario")
    public String agregarComentario(
            @PathVariable String id,
            @RequestParam String titulo,
            @RequestParam String comentario,
            RedirectAttributes flash) {
        platilloService.agregarComentario(id, titulo, comentario);
        flash.addFlashAttribute("mensajeExito", "Reseña agregada al platillo.");
        return "redirect:/platillos/ver/" + id;
    }

    @PostMapping("/eliminar/{id}")
    public String eliminarPlatillo(@PathVariable String id, RedirectAttributes flash) {
        platilloService.eliminarLogico(id);
        flash.addFlashAttribute("mensajeExito", "Platillo eliminado del catálogo.");
        return "redirect:/platillos";
    }
}