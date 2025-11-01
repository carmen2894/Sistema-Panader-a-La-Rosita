package com.panaderia.panaderia.controller;

import com.panaderia.panaderia.model.Finanzas;
import com.panaderia.panaderia.repository.FinanzasRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/finanzas")
public class FinanzasController {

    @Autowired
    private FinanzasRepository finanzasRepository;

    
    private boolean esGerente(HttpSession session) {
        String tipoUsuario = (String) session.getAttribute("tipoUsuario");
        return "Gerente".equalsIgnoreCase(tipoUsuario);
    }

    
    @GetMapping
    public ResponseEntity<List<Finanzas>> getAllFinanzas() {
        List<Finanzas> lista = finanzasRepository.findAllByActivoTrue();
        return ResponseEntity.ok(lista);
    }

    
    @GetMapping("/{id}")
    public ResponseEntity<?> getFinanzaById(@PathVariable Integer id) {
        Optional<Finanzas> finanzaOpt = finanzasRepository.findByIdFinanzasAndActivoTrue(id);
        return finanzaOpt
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Finanza no encontrada o inactiva"));
    }

    
    @PostMapping
    public ResponseEntity<?> createFinanza(@RequestBody Finanzas finanza, HttpSession session) {
        if (!esGerente(session)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Error: sin permiso para crear finanza");
        }

        if (finanza.getCostoProduccion() != null && finanza.getIngresosVenta() != null) {
            finanza.setGananciaNeta(finanza.getIngresosVenta() - finanza.getCostoProduccion());
        }
        finanza.setActivo(true);
        Finanzas guardada = finanzasRepository.save(finanza);
        return ResponseEntity.status(HttpStatus.CREATED).body(guardada);
    }

    
    @PutMapping("/{id}")
    public ResponseEntity<?> updateFinanza(@PathVariable Integer id,
                                           @RequestBody Finanzas finanzaDetails,
                                           HttpSession session) {
        if (!esGerente(session)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Error: sin permiso para actualizar finanza");
        }

        Optional<Finanzas> finanzaOpt = finanzasRepository.findByIdFinanzasAndActivoTrue(id);
        if (finanzaOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Finanza no encontrada o inactiva");
        }

        Finanzas finanza = finanzaOpt.get();
        finanza.setFecha(finanzaDetails.getFecha());
        finanza.setCostoProduccion(finanzaDetails.getCostoProduccion());
        finanza.setIngresosVenta(finanzaDetails.getIngresosVenta());

        if (finanza.getCostoProduccion() != null && finanza.getIngresosVenta() != null) {
            finanza.setGananciaNeta(finanza.getIngresosVenta() - finanza.getCostoProduccion());
        }

        finanza.setActivo(true);
        Finanzas actualizada = finanzasRepository.save(finanza);
        return ResponseEntity.ok(actualizada);
    }

    
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteFinanza(@PathVariable Integer id, HttpSession session) {
        if (!esGerente(session)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Error: sin permiso para eliminar finanza");
        }

        Optional<Finanzas> finanzaOpt = finanzasRepository.findByIdFinanzasAndActivoTrue(id);
        if (finanzaOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Finanza no encontrada o ya inactiva");
        }

        Finanzas finanza = finanzaOpt.get();
        finanza.setActivo(false);
        finanzasRepository.save(finanza);
        return ResponseEntity.ok("Finanza desactivada correctamente (borrado lógico)");
    }
}