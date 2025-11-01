package com.panaderia.panaderia.viewcontroller;

import com.panaderia.panaderia.model.Finanzas;
import com.panaderia.panaderia.model.Usuario;
import com.panaderia.panaderia.repository.FinanzasRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpSession;
import java.util.List;

@Controller
@RequestMapping("/vista/finanzas")
public class FinanzasViewController {

    private final FinanzasRepository finanzasRepository;

    public FinanzasViewController(FinanzasRepository finanzasRepository) {
        this.finanzasRepository = finanzasRepository;
    }

    
    private boolean esGerente(HttpSession session) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        return usuario != null && usuario.getTipoUsuario() != null
               && "GERENTE".equalsIgnoreCase(usuario.getTipoUsuario().getNombreTipoUsuario());
    }

    
    @GetMapping
    public String mostrarFinanzas(HttpSession session, Model model) {
        List<Finanzas> listaFinanzas = finanzasRepository.findAllByActivoTrue();
        model.addAttribute("listaFinanzas", listaFinanzas);
        model.addAttribute("nuevaFinanza", new Finanzas());

       
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        String tipoUsuarioActual = usuario != null && usuario.getTipoUsuario() != null
                                   ? usuario.getTipoUsuario().getNombreTipoUsuario().toUpperCase()
                                   : "INVITADO";
        model.addAttribute("tipoUsuarioActual", tipoUsuarioActual);

        return "finanzas";
    }

    
    @PostMapping("/agregar")
    public String agregarFinanza(@ModelAttribute Finanzas nuevaFinanza, HttpSession session) {
        if (!esGerente(session)) return "redirect:/vista/finanzas?error=sinpermiso";

        if (nuevaFinanza.getCostoProduccion() != null && nuevaFinanza.getIngresosVenta() != null) {
            nuevaFinanza.setGananciaNeta(nuevaFinanza.getIngresosVenta() - nuevaFinanza.getCostoProduccion());
        }

        nuevaFinanza.setActivo(true);
        finanzasRepository.save(nuevaFinanza);
        return "redirect:/vista/finanzas";
    }

    
    @GetMapping("/editar/{id}")
    public String editarFinanza(@PathVariable Integer id, HttpSession session, Model model) {
        if (!esGerente(session)) return "redirect:/vista/finanzas?error=sinpermiso";

        Finanzas finanza = finanzasRepository.findByIdFinanzasAndActivoTrue(id)
                .orElseThrow(() -> new IllegalArgumentException("ID de finanza no válido o inactivo: " + id));

        model.addAttribute("finanza", finanza);

        Usuario usuario = (Usuario) session.getAttribute("usuario");
        String tipoUsuarioActual = usuario != null && usuario.getTipoUsuario() != null
                                   ? usuario.getTipoUsuario().getNombreTipoUsuario().toUpperCase()
                                   : "INVITADO";
        model.addAttribute("tipoUsuarioActual", tipoUsuarioActual);

        return "editar_finanza";
    }

    
    @PostMapping("/actualizar")
    public String actualizarFinanza(@ModelAttribute Finanzas finanza, HttpSession session) {
        if (!esGerente(session)) return "redirect:/vista/finanzas?error=sinpermiso";

        if (finanza.getCostoProduccion() != null && finanza.getIngresosVenta() != null) {
            finanza.setGananciaNeta(finanza.getIngresosVenta() - finanza.getCostoProduccion());
        }

        finanza.setActivo(true);
        finanzasRepository.save(finanza);
        return "redirect:/vista/finanzas";
    }

    
    @GetMapping("/eliminar/{id}")
    public String eliminarFinanza(@PathVariable Integer id, HttpSession session) {
        if (!esGerente(session)) return "redirect:/vista/finanzas?error=sinpermiso";

        Finanzas finanza = finanzasRepository.findByIdFinanzasAndActivoTrue(id)
                .orElseThrow(() -> new IllegalArgumentException("ID de finanza no válido o ya inactivo"));

        finanza.setActivo(false);
        finanzasRepository.save(finanza);
        return "redirect:/vista/finanzas";
    }
}