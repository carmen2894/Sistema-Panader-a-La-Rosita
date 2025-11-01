package com.panaderia.panaderia.viewcontroller;

import com.panaderia.panaderia.model.Usuario;
import com.panaderia.panaderia.model.TipoUsuario;
import com.panaderia.panaderia.repository.UsuarioRepository;
import com.panaderia.panaderia.repository.TipoUsuarioRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class UsuarioViewController {

    private final UsuarioRepository usuarioRepository;
    private final TipoUsuarioRepository tipoUsuarioRepository;

    public UsuarioViewController(UsuarioRepository usuarioRepository, TipoUsuarioRepository tipoUsuarioRepository) {
        this.usuarioRepository = usuarioRepository;
        this.tipoUsuarioRepository = tipoUsuarioRepository;
    }

   
    @GetMapping("/usuarios/login")
    public String mostrarLogin(Model model) {
        model.addAttribute("usuario", new Usuario());
        return "login";
    }

   
    @PostMapping("/usuarios/login")
    public String procesarLogin(@ModelAttribute Usuario usuario, HttpSession session, Model model) {
        Usuario user = usuarioRepository.findByNombreUsuarioAndContrasenaAndActivoTrue(
                usuario.getNombreUsuario(),
                usuario.getContrasena()
        );

        if (user != null) {
            session.setAttribute("usuario", user);
            
            session.setAttribute("rol", user.getTipoUsuario().getNombreTipoUsuario().toUpperCase());
            return "redirect:/dashboard";
        } else {
            model.addAttribute("error", "Usuario o contraseña incorrectos");
            return "login";
        }
    }

    
    @GetMapping("/dashboard")
    public String mostrarDashboard(HttpSession session, Model model) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null) {
            return "redirect:/usuarios/login";
        }

        model.addAttribute("nombreUsuario", usuario.getNombre());
        model.addAttribute("rolUsuario", usuario.getTipoUsuario().getNombreTipoUsuario());
        return "dashboard"; 
    }

    
    @GetMapping("/vista/usuarios")
    public String mostrarUsuarios(Model model, HttpSession session) {
        if (!haySesionActiva(session)) return "redirect:/usuarios/login";

        List<Usuario> usuarios = usuarioRepository.findAllActivos();
        List<TipoUsuario> tipos = tipoUsuarioRepository.findAll();

        model.addAttribute("listaUsuarios", usuarios);
        model.addAttribute("nuevoUsuario", new Usuario());
        model.addAttribute("listaTipos", tipos);
        model.addAttribute("rolSesion", session.getAttribute("rol"));
        return "usuario";
    }

   
    @PostMapping("/usuario/agregar")
    public String agregarUsuario(@ModelAttribute Usuario nuevoUsuario, HttpSession session) {
        if (!tienePermiso(session, "GERENTE", "COORDINADOR")) {
            return "redirect:/vista/usuarios?error=permiso";
        }

        if (nuevoUsuario.getTipoUsuario() == null || nuevoUsuario.getTipoUsuario().getIdTipoUsuario() == null) {
            nuevoUsuario.setTipoUsuario(tipoUsuarioRepository.findById(1).orElse(null));
        } else {
            TipoUsuario tipo = tipoUsuarioRepository.findById(nuevoUsuario.getTipoUsuario().getIdTipoUsuario())
                    .orElse(tipoUsuarioRepository.findById(1).orElse(null));
            nuevoUsuario.setTipoUsuario(tipo);
        }

        nuevoUsuario.setActivo(true);
        usuarioRepository.save(nuevoUsuario);
        return "redirect:/vista/usuarios";
    }

    
    @GetMapping("/usuario/eliminar/{id}")
    public String eliminarUsuario(@PathVariable Integer id, HttpSession session) {
        if (!tienePermiso(session, "GERENTE", "COORDINADOR")) {
            return "redirect:/vista/usuarios?error=permiso";
        }

        Usuario usuario = usuarioRepository.findByIdUsuarioAndActivoTrue(id)
                .orElseThrow(() -> new IllegalArgumentException("ID no válido o usuario inactivo: " + id));

        usuario.setActivo(false);
        usuarioRepository.save(usuario);
        return "redirect:/vista/usuarios";
    }

    
    @GetMapping("/usuario/editar/{id}")
    public String editarUsuario(@PathVariable Integer id, Model model, HttpSession session) {
        if (!tienePermiso(session, "GERENTE", "COORDINADOR")) {
            return "redirect:/vista/usuarios?error=permiso";
        }

        Usuario usuario = usuarioRepository.findByIdUsuarioAndActivoTrue(id)
                .orElseThrow(() -> new IllegalArgumentException("ID no válido o usuario inactivo: " + id));
        List<TipoUsuario> listaTipos = tipoUsuarioRepository.findAll();

        model.addAttribute("usuario", usuario);
        model.addAttribute("listaTipos", listaTipos);
        model.addAttribute("rolSesion", session.getAttribute("rol"));
        return "editar_usuario";
    }

    
    @PostMapping("/usuario/actualizar")
    public String actualizarUsuario(@ModelAttribute Usuario usuario, HttpSession session) {
        if (!tienePermiso(session, "GERENTE", "COORDINADOR")) {
            return "redirect:/vista/usuarios?error=permiso";
        }

        Usuario existente = usuarioRepository.findByIdUsuarioAndActivoTrue(usuario.getIdUsuario())
                .orElseThrow(() -> new IllegalArgumentException("ID no válido o usuario inactivo: " + usuario.getIdUsuario()));

        if (usuario.getContrasena() == null || usuario.getContrasena().isEmpty()) {
            usuario.setContrasena(existente.getContrasena());
        }

        if (usuario.getTipoUsuario() != null && usuario.getTipoUsuario().getIdTipoUsuario() != null) {
            TipoUsuario tipo = tipoUsuarioRepository.findById(usuario.getTipoUsuario().getIdTipoUsuario())
                    .orElse(existente.getTipoUsuario());
            usuario.setTipoUsuario(tipo);
        } else {
            usuario.setTipoUsuario(existente.getTipoUsuario());
        }

        usuario.setActivo(existente.getActivo());
        usuarioRepository.save(usuario);
        return "redirect:/vista/usuarios";
    }

   
    @GetMapping("/vista/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/usuarios/login";
    }

    private boolean tienePermiso(HttpSession session, String... rolesPermitidos) {
        String rol = (String) session.getAttribute("rol");
        if (rol == null) return false;
        rol = rol.toUpperCase(); 
        for (String r : rolesPermitidos) {
            if (rol.equals(r.toUpperCase())) return true;
        }
        return false;
    }

   
    private boolean haySesionActiva(HttpSession session) {
        return session.getAttribute("usuario") != null;
    }
}