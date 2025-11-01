package com.panaderia.panaderia.model;

import java.util.List;

import jakarta.persistence.*;

@Entity
@Table(name = "tipousuario") 
public class TipoUsuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_tipo_usuario")
    private Integer idTipoUsuario;

    @Column(name = "nombre_tipo_usuario", nullable = false, length = 50)
    private String nombreTipoUsuario;

    @Column(name = "permisos", length = 100)
    private String permisos;

    @OneToMany(mappedBy = "tipoUsuario", cascade = CascadeType.ALL)
    private List<Usuario> usuarios;

   
    public TipoUsuario() {
    }

    
    public TipoUsuario(String nombreTipoUsuario, String permisos) {
        this.nombreTipoUsuario = nombreTipoUsuario;
        this.permisos = permisos;
    }

    
    public Integer getIdTipoUsuario() {
        return idTipoUsuario;
    }

    public void setIdTipoUsuario(Integer idTipoUsuario) {
        this.idTipoUsuario = idTipoUsuario;
    }

    public String getNombreTipoUsuario() {
        return nombreTipoUsuario;
    }

    public void setNombreTipoUsuario(String nombreTipoUsuario) {
        this.nombreTipoUsuario = nombreTipoUsuario;
    }

    public String getPermisos() {
        return permisos;
    }

    public void setPermisos(String permisos) {
        this.permisos = permisos;
    }

    public List<Usuario> getUsuarios() {
        return usuarios;
    }

    public void setUsuarios(List<Usuario> usuarios) {
        this.usuarios = usuarios;

    }

   @Column(name = "activo")
private Boolean activo = true; 

public Boolean getActivo() {
    return activo;
}

public void setActivo(Boolean activo) {
    this.activo = activo;

}



}