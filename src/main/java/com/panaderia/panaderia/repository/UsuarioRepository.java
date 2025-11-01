package com.panaderia.panaderia.repository;

import com.panaderia.panaderia.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

    
    Usuario findByNombreUsuarioAndContrasena(String nombreUsuario, String contrasena);

    
    Usuario findByNombreUsuario(String nombreUsuario);

    
    @Query("SELECT u FROM Usuario u WHERE u.activo = true")
    List<Usuario> findAllActivos();

    
    @Query("SELECT u FROM Usuario u WHERE u.activo = false")
    List<Usuario> findAllInactivos();

    
    Optional<Usuario> findByIdUsuarioAndActivoTrue(Integer idUsuario);

   
    Usuario findByNombreUsuarioAndContrasenaAndActivoTrue(String nombreUsuario, String contrasena);
}