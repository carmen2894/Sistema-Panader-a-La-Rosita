package com.panaderia.panaderia.controller;

import com.panaderia.panaderia.model.Usuario;
import com.panaderia.panaderia.repository.UsuarioRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios") 
public class UsuarioController {

    @Autowired
    private UsuarioRepository usuarioRepository;

    
    @GetMapping
    public List<Usuario> getAllUsuarios() {
        return usuarioRepository.findAllActivos();
    }

   
    @GetMapping("/{id}")
    public Usuario getUsuarioById(@PathVariable Integer id) {
        return usuarioRepository.findByIdUsuarioAndActivoTrue(id).orElse(null);
    }

   
    @PostMapping
    public Usuario crearUsuario(@RequestBody Usuario usuario, HttpSession session) {
        if (!tienePermiso(session, "GERENTE", "COORDINADOR")) {
            throw new RuntimeException("No tienes permisos para crear usuarios");
        }
        usuario.setActivo(true);
        return usuarioRepository.save(usuario);
    }

    
    @PutMapping("/{id}")
    public Usuario actualizarUsuario(@PathVariable Integer id, @RequestBody Usuario usuarioDetails, HttpSession session) {
        if (!tienePermiso(session, "GERENTE", "COORDINADOR")) {
            throw new RuntimeException("No tienes permisos para actualizar usuarios");
        }

        return usuarioRepository.findByIdUsuarioAndActivoTrue(id).map(usuario -> {
            usuario.setNombre(usuarioDetails.getNombre());
            usuario.setNombreUsuario(usuarioDetails.getNombreUsuario());

            if (usuarioDetails.getContrasena() != null && !usuarioDetails.getContrasena().isEmpty()) {
                usuario.setContrasena(usuarioDetails.getContrasena());
            }

            return usuarioRepository.save(usuario);
        }).orElse(null);
    }

   
    @DeleteMapping("/{id}")
    public String eliminarUsuario(@PathVariable Integer id, HttpSession session) {
        if (!tienePermiso(session, "GERENTE", "COORDINADOR")) {
            return "No tienes permisos para eliminar usuarios";
        }

        return usuarioRepository.findByIdUsuarioAndActivoTrue(id).map(usuario -> {
            usuario.setActivo(false);
            usuarioRepository.save(usuario);
            return "Usuario eliminado (borrado lógico) con éxito";
        }).orElse("Usuario no encontrado");
    }

    
    private boolean tienePermiso(HttpSession session, String... rolesPermitidos) {
        String rol = (String) session.getAttribute("rol");
        if (rol == null) return false;
        for (String r : rolesPermitidos) {
            if (rol.equals(r)) return true;
        }
        return false;
    }
}