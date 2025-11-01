package com.panaderia.panaderia.viewcontroller;

import com.panaderia.panaderia.model.Producto;
import com.panaderia.panaderia.model.Usuario;
import com.panaderia.panaderia.repository.ProductoRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class ProductoViewController {

    private final ProductoRepository productoRepository;

    public ProductoViewController(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }

    
    @GetMapping("/vista/productos")
    public String mostrarProductos(Model model, HttpSession session) {
        List<Producto> listaProductos = productoRepository.findAllByActivoTrue();
        model.addAttribute("listaProductos", listaProductos);
        model.addAttribute("nuevoProducto", new Producto());

      
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        String rol = (usuario != null && usuario.getTipoUsuario() != null)
                     ? usuario.getTipoUsuario().getNombreTipoUsuario().toUpperCase()
                     : "SOLO_LECTURA";
        model.addAttribute("rolUsuario", rol);

        return "producto";
    }

    
    @PostMapping("/producto/agregar")
    public String agregarProducto(@ModelAttribute Producto nuevoProducto, HttpSession session) {
        if (!tienePermiso(session, "GERENTE", "COORDINADOR", "EMPLEADO")) {
            return "redirect:/vista/productos?error=permiso";
        }

        nuevoProducto.setActivo(true);
        productoRepository.save(nuevoProducto);
        return "redirect:/vista/productos";
    }

    
    @GetMapping("/producto/eliminar/{id}")
    public String eliminarProducto(@PathVariable Integer id, HttpSession session) {
        if (!tienePermiso(session, "GERENTE", "COORDINADOR", "EMPLEADO")) {
            return "redirect:/vista/productos?error=permiso";
        }

        productoRepository.findById(id).ifPresent(prod -> {
            prod.setActivo(false);
            productoRepository.save(prod);
        });
        return "redirect:/vista/productos";
    }

    
    @GetMapping("/producto/editar/{id}")
    public String editarProducto(@PathVariable Integer id, Model model, HttpSession session) {
        if (!tienePermiso(session, "GERENTE", "COORDINADOR", "EMPLEADO")) {
            return "redirect:/vista/productos?error=permiso";
        }

        Producto producto = productoRepository.findByIdProductoAndActivoTrue(id)
                .orElseThrow(() -> new IllegalArgumentException("ID no válido: " + id));
        model.addAttribute("producto", producto);

        Usuario usuario = (Usuario) session.getAttribute("usuario");
        String rol = (usuario != null && usuario.getTipoUsuario() != null)
                     ? usuario.getTipoUsuario().getNombreTipoUsuario().toUpperCase()
                     : "SOLO_LECTURA";
        model.addAttribute("rolUsuario", rol);

        return "editar_producto";
    }

    
    @PostMapping("/producto/actualizar")
    public String actualizarProducto(@ModelAttribute Producto producto, HttpSession session) {
        if (!tienePermiso(session, "GERENTE", "COORDINADOR", "EMPLEADO")) {
            return "redirect:/vista/productos?error=permiso";
        }

        productoRepository.findById(producto.getIdProducto()).ifPresent(ex -> {
            producto.setActivo(ex.getActivo());
            productoRepository.save(producto);
        });

        return "redirect:/vista/productos";
    }

    
    private boolean tienePermiso(HttpSession session, String... rolesPermitidos) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null || usuario.getTipoUsuario() == null) return false;

        String rolUsuario = usuario.getTipoUsuario().getNombreTipoUsuario().toUpperCase();
        for (String rolPermitido : rolesPermitidos) {
            if (rolUsuario.equals(rolPermitido.toUpperCase())) return true;
        }
        return false;
    }
}