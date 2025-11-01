package com.panaderia.panaderia.viewcontroller;

import com.panaderia.panaderia.model.TipoUsuario;
import com.panaderia.panaderia.model.Usuario;
import com.panaderia.panaderia.repository.TipoUsuarioRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/vista/tipoUsuarios")
public class TipoUsuarioViewController {

    private final TipoUsuarioRepository tipoUsuarioRepository;

    public TipoUsuarioViewController(TipoUsuarioRepository tipoUsuarioRepository) {
        this.tipoUsuarioRepository = tipoUsuarioRepository;
    }

    
    @GetMapping
    public String mostrarTipoUsuarios(Model model, HttpSession session) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null) {
            return "redirect:/usuarios/login";
        }

        List<TipoUsuario> listaTipos = tipoUsuarioRepository.findAllActivos();
        String tipoUsuarioActual = usuario.getTipoUsuario().getNombreTipoUsuario().toUpperCase();

        model.addAttribute("listaTipos", listaTipos);
        model.addAttribute("nuevoTipoUsuario", new TipoUsuario());
        model.addAttribute("tipoUsuarioActual", tipoUsuarioActual); // <-- Para el HTML
        return "tipo_usuario";
    }

    
    @PostMapping("/agregar")
    public String agregarTipoUsuario(@ModelAttribute TipoUsuario nuevoTipo, HttpSession session) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (!tienePermiso(usuario, "GERENTE")) {
            return "redirect:/vista/tipoUsuarios?error=Sin permisos para agregar";
        }

        nuevoTipo.setActivo(true);
        tipoUsuarioRepository.save(nuevoTipo);
        return "redirect:/vista/tipoUsuarios";
    }

   
    @GetMapping("/editar/{id}")
    public String editarTipoUsuario(@PathVariable Integer id, Model model, HttpSession session) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (!tienePermiso(usuario, "GERENTE")) {
            return "redirect:/vista/tipoUsuarios?error=Sin permisos para editar";
        }

        TipoUsuario tipo = tipoUsuarioRepository.findByIdAndActivoTrue(id);
        if (tipo == null) {
            throw new IllegalArgumentException("ID no válido o tipo inactivo: " + id);
        }

        model.addAttribute("tipoUsuario", tipo);
        model.addAttribute("tipoUsuarioActual", usuario.getTipoUsuario().getNombreTipoUsuario().toUpperCase());
        return "/vista/editar_tipo_usuario";
    }

    
    @PostMapping("/actualizar")
    public String actualizarTipoUsuario(@ModelAttribute TipoUsuario tipoUsuario, HttpSession session) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (!tienePermiso(usuario, "GERENTE")) {
            return "redirect:/vista/tipoUsuarios?error=Sin permisos para actualizar";
        }

        TipoUsuario existente = tipoUsuarioRepository.findById(tipoUsuario.getIdTipoUsuario())
                .orElseThrow(() -> new IllegalArgumentException("ID no válido: " + tipoUsuario.getIdTipoUsuario()));

        existente.setNombreTipoUsuario(tipoUsuario.getNombreTipoUsuario());
        existente.setPermisos(tipoUsuario.getPermisos());
        existente.setActivo(existente.getActivo());

        tipoUsuarioRepository.save(existente);
        return "redirect:/vista/tipoUsuarios";
    }

    
    @GetMapping("/eliminar/{id}")
    public String eliminarTipoUsuario(@PathVariable Integer id, HttpSession session) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (!tienePermiso(usuario, "GERENTE")) {
            return "redirect:/vista/tipoUsuarios?error=Sin permisos para eliminar";
        }

        TipoUsuario tipo = tipoUsuarioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("ID no válido: " + id));

        tipo.setActivo(false);
        tipoUsuarioRepository.save(tipo);
        return "redirect:/vista/tipoUsuarios";
    }

    
    private boolean tienePermiso(Usuario usuario, String... rolesPermitidos) {
        if (usuario == null || usuario.getTipoUsuario() == null) return false;
        String rol = usuario.getTipoUsuario().getNombreTipoUsuario().toUpperCase();
        for (String r : rolesPermitidos) {
            if (rol.equals(r.toUpperCase())) return true;
        }
        return false;
    }
}