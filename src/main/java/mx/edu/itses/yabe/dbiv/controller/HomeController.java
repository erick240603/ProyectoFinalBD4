package mx.edu.itses.yabe.dbiv.controller;

import lombok.RequiredArgsConstructor;
import mx.edu.itses.yabe.dbiv.service.EmpleadoService;
import mx.edu.itses.yabe.dbiv.service.IngredienteService;
import mx.edu.itses.yabe.dbiv.service.PlatilloService;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final PlatilloService platilloService;
    private final IngredienteService ingredienteService;
    private final EmpleadoService empleadoService;

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("totalPlatillos", platilloService.listarPaginado(null, PageRequest.of(0, 1)).getTotalElements());
        model.addAttribute("totalIngredientes", ingredienteService.listarPaginado(null, PageRequest.of(0, 1)).getTotalElements());
        model.addAttribute("totalEmpleados", empleadoService.listarPaginado(null, PageRequest.of(0, 1)).getTotalElements());
        model.addAttribute("stockBajo", ingredienteService.listarStockBajo(15));
        model.addAttribute("reporteCategorias", platilloService.obtenerEstadisticasPorCategoria());
        return "home/index";
    }
}