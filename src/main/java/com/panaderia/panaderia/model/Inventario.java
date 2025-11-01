package com.panaderia.panaderia.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;

@Data
@Entity
@Table(name = "inventario")
public class Inventario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_registro")
    private Integer idRegistro;

    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_producto", referencedColumnName = "id_producto", nullable = false)
    private Producto producto;

    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario", referencedColumnName = "id_usuario", nullable = false)
    private Usuario usuario;

    @Column(name = "fecha", nullable = false)
    private LocalDate fecha;

    @Column(name = "cant_prod", nullable = false)
    private Integer cantProd;

    @Column(name = "stock_actual", nullable = false)
    private Integer stockActual;

    @Column(name = "activo", nullable = false)
    private Boolean activo = true;

    
    public boolean isActivo() {
        return Boolean.TRUE.equals(activo);
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    
    public void actualizarStock(Integer cantidadNueva) {
        if (cantidadNueva != null && cantidadNueva >= 0) {
            this.stockActual = cantidadNueva;
        }
    }

   
    @Override
    public String toString() {
        return "Inventario{" +
                "idRegistro=" + idRegistro +
                ", producto=" + (producto != null ? producto.getNombre() : "N/A") +
                ", usuario=" + (usuario != null ? usuario.getNombreUsuario() : "N/A") +
                ", fecha=" + fecha +
                ", cantProd=" + cantProd +
                ", stockActual=" + stockActual +
                ", activo=" + activo +
                '}';
    }
}