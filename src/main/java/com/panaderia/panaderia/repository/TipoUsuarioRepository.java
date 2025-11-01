package com.panaderia.panaderia.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.panaderia.panaderia.model.TipoUsuario;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

@Repository
public interface TipoUsuarioRepository extends JpaRepository<TipoUsuario, Integer> {

      
    @Query("SELECT t FROM TipoUsuario t WHERE t.activo = true")
    List<TipoUsuario> findAllActivos();

    
    @Query("SELECT t FROM TipoUsuario t WHERE t.activo = false")
    List<TipoUsuario> findAllInactivos();

    
    @Query("SELECT t FROM TipoUsuario t WHERE t.idTipoUsuario = :id AND t.activo = true")
    TipoUsuario findByIdAndActivoTrue(Integer id);

}
