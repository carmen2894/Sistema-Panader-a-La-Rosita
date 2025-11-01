package com.panaderia.panaderia.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;

@Data
@Entity
@Table(name = "finanzas")

public class Finanzas {

     @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_finanza")
    private Integer idFinanzas;

    @Column(name = "fecha", nullable = false)
    private LocalDate fecha;

    @Column(name = "costo_produccion", nullable = false)
    private Double costoProduccion;

    @Column(name = "ingresos_venta", nullable = false)
    private Double ingresosVenta;

    @Column(name = "ganancia_neta", nullable = false)
    private Double gananciaNeta;

    @Column(nullable = false)
    private Boolean activo = true;
}