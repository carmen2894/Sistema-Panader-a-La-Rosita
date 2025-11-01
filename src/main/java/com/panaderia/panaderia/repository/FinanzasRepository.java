package com.panaderia.panaderia.repository;

import com.panaderia.panaderia.model.Finanzas;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;


@Repository
public interface FinanzasRepository extends JpaRepository<Finanzas, Integer> {

      
    List<Finanzas> findAllByActivoTrue();

  
    Optional<Finanzas> findByIdFinanzasAndActivoTrue(Integer idFinanzas);
}