package com.panaderia.panaderia.controller;

import com.panaderia.panaderia.model.Producto;
import com.panaderia.panaderia.model.Usuario;
import com.panaderia.panaderia.repository.ProductoRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/productos")
public class ProductoController {

    @Autowired
    private ProductoRepository productoRepository;

 
    @GetMapping
    public List<Producto> getAllProductos() {
        return productoRepository.findAllByActivoTrue();
    }

    
    @GetMapping("/{id}")
    public Producto getProductoById(@PathVariable Integer id) {
        return productoRepository.findByIdProductoAndActivoTrue(id).orElse(null);
    }

    @PostMapping
    public Producto createProducto(@RequestBody Producto producto, HttpSession session) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null || "SOLO_LECTURA".equals(usuario.getTipoUsuario().getNombreTipoUsuario())) {
            throw new RuntimeException("No tiene permiso para agregar productos");
        }

        producto.setActivo(true);
        return productoRepository.save(producto);
    }

   
    @PutMapping("/{id}")
    public Producto updateProducto(@PathVariable Integer id, @RequestBody Producto producto, HttpSession session) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null || "SOLO_LECTURA".equals(usuario.getTipoUsuario().getNombreTipoUsuario())) {
            throw new RuntimeException("No tiene permiso para editar productos");
        }

        return productoRepository.findById(id).map(existente -> {
            producto.setIdProducto(id);
            producto.setActivo(existente.getActivo()); 
            return productoRepository.save(producto);
        }).orElseThrow(() -> new RuntimeException("Producto no encontrado"));
    }

    
    @DeleteMapping("/{id}")
    public String deleteProducto(@PathVariable Integer id, HttpSession session) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null || "SOLO_LECTURA".equals(usuario.getTipoUsuario().getNombreTipoUsuario())) {
            return "No tiene permiso para eliminar productos";
        }

        return productoRepository.findById(id).map(prod -> {
            prod.setActivo(false);
            productoRepository.save(prod);
            return "Producto eliminado (borrado lógico) con éxito";
        }).orElse("Producto no encontrado");
    }
}