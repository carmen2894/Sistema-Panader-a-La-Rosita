package com.panaderia.panaderia.repository;

import com.panaderia.panaderia.model.Inventario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InventarioRepository extends JpaRepository<Inventario, Integer> {

    
    Optional<Inventario> findByIdRegistroAndActivoTrue(Integer idRegistro);

    
    List<Inventario> findAllByActivoTrue();

    
    Optional<Inventario> findByIdRegistro(Integer idRegistro);
}


