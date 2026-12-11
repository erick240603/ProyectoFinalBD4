package mx.edu.itses.yabe.dbiv.controller;

import lombok.RequiredArgsConstructor;
import mx.edu.itses.yabe.dbiv.dto.IngredienteCatalogoDTO;
import mx.edu.itses.yabe.dbiv.model.Ingrediente;
import mx.edu.itses.yabe.dbiv.service.IngredienteService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/ingredientes")
@RequiredArgsConstructor
public class IngredientesController {

    private final IngredienteService ingredienteService;

    @GetMapping
    public String listarIngredientes(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "8") int size,
            @RequestParam(required = false) String txtBuscar,
            Model model) {

        Page<IngredienteCatalogoDTO> pagina = ingredienteService.listarPaginado(txtBuscar, PageRequest.of(page, size));
        model.addAttribute("ingredientes", pagina.getContent());
        model.addAttribute("pagina", pagina);
        model.addAttribute("txtBuscar", txtBuscar);
        return "ingredientes/index";
    }

    @GetMapping("/modificar/{id}")
    @ResponseBody
    public ResponseEntity<Ingrediente> obtenerParaModificar(@PathVariable String id) {
        return ingredienteService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/guardar")
    public String guardarIngrediente(
            @ModelAttribute Ingrediente ingrediente,
            @RequestParam(defaultValue = "false") boolean modoEdicion,
            RedirectAttributes flash) {
        try {
            if (!modoEdicion) {
                ingrediente.setId(null);
            }
            ingredienteService.guardar(ingrediente);
            flash.addFlashAttribute("mensajeExito",
                    modoEdicion ? "Ingrediente actualizado." : "Ingrediente registrado en inventario.");
        } catch (Exception e) {
            flash.addFlashAttribute("mensajeError", "Error (posible nombre duplicado): " + e.getMessage());
        }
        return "redirect:/ingredientes";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminarIngrediente(@PathVariable String id, RedirectAttributes flash) {
        ingredienteService.eliminarLogico(id);
        flash.addFlashAttribute("mensajeExito", "Ingrediente dado de baja del inventario.");
        return "redirect:/ingredientes";
    }
}