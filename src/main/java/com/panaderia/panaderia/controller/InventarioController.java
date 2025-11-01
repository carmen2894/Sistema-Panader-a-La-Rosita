package com.panaderia.panaderia.controller;

import com.panaderia.panaderia.model.Inventario;
import com.panaderia.panaderia.model.Usuario;
import com.panaderia.panaderia.repository.InventarioRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/inventario")
public class InventarioController {

    @Autowired
    private InventarioRepository inventarioRepository;

    
    @GetMapping
    public ResponseEntity<List<Inventario>> getAllInventario() {
        List<Inventario> lista = inventarioRepository.findAllByActivoTrue();
        return ResponseEntity.ok(lista);
    }

    
    @GetMapping("/{id}")
    public ResponseEntity<?> getInventarioById(@PathVariable Integer id) {
        Optional<Inventario> inventarioOpt = inventarioRepository.findByIdRegistroAndActivoTrue(id);
        if (inventarioOpt.isPresent()) {
            return ResponseEntity.ok(inventarioOpt.get());
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Inventario no encontrado o inactivo.");
        }
    }

    
    @PostMapping
    public ResponseEntity<?> createInventario(@RequestBody Inventario inventario, HttpSession session) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("No hay usuario autenticado en la sesión.");
        }

        String rol = usuario.getTipoUsuario().getNombreTipoUsuario();
        if (!rol.equalsIgnoreCase("Gerente") && !rol.equalsIgnoreCase("Coordinador")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Sin permiso para crear inventario.");
        }

        if (inventario.getProducto() == null || inventario.getUsuario() == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Producto y usuario son obligatorios.");
        }

        inventario.setActivo(true);
        Inventario saved = inventarioRepository.save(inventario);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    
    @PutMapping("/{id}")
    public ResponseEntity<?> updateInventario(@PathVariable Integer id, @RequestBody Inventario inventario, HttpSession session) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("No hay usuario autenticado en la sesión.");
        }

        String rol = usuario.getTipoUsuario().getNombreTipoUsuario();
        if (!rol.equalsIgnoreCase("Gerente") && !rol.equalsIgnoreCase("Coordinador")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Sin permiso para actualizar inventario.");
        }

        Optional<Inventario> inventarioOpt = inventarioRepository.findByIdRegistroAndActivoTrue(id);
        if (inventarioOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Inventario no encontrado o inactivo.");
        }

        Inventario existente = inventarioOpt.get();

        if (inventario.getProducto() != null) {
            existente.setProducto(inventario.getProducto());
        }
        if (inventario.getUsuario() != null) {
            existente.setUsuario(inventario.getUsuario());
        }
        existente.setCantProd(inventario.getCantProd());
        existente.setStockActual(inventario.getStockActual());
        existente.setFecha(inventario.getFecha());

        inventarioRepository.save(existente);
        return ResponseEntity.ok(existente);
    }

    
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteInventario(@PathVariable Integer id, HttpSession session) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("No hay usuario autenticado en la sesión.");
        }

        String rol = usuario.getTipoUsuario().getNombreTipoUsuario();
        if (!rol.equalsIgnoreCase("Gerente") && !rol.equalsIgnoreCase("Coordinador")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Sin permiso para eliminar inventario.");
        }

        Optional<Inventario> inventarioOpt = inventarioRepository.findByIdRegistroAndActivoTrue(id);
        if (inventarioOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Inventario no encontrado o ya inactivo.");
        }

        Inventario inv = inventarioOpt.get();
        inv.setActivo(false);
        inventarioRepository.save(inv);

        return ResponseEntity.ok("Inventario desactivado correctamente (borrado lógico).");
    }
}