package com.biblioteca.biblioteca.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "multas")
public class Multa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Double monto;

    private LocalDate fechaGeneracion;

    @OneToOne
    @JoinColumn(name = "prestamo_id")
    private Prestamo prestamo;

    private boolean pagada = false;

    public Multa() {}

    // getters y setters
    public Long getId(){return id;}
    public void setId(Long id){this.id = id;}
    public Double getMonto(){return monto;}
    public void setMonto(Double monto){this.monto = monto;}
    public LocalDate getFechaGeneracion(){return fechaGeneracion;}
    public void setFechaGeneracion(LocalDate fechaGeneracion){this.fechaGeneracion = fechaGeneracion;}
    public Prestamo getPrestamo(){return prestamo;}
    public void setPrestamo(Prestamo prestamo){this.prestamo = prestamo;}
    public boolean isPagada(){return pagada;}
    public void setPagada(boolean pagada){this.pagada = pagada;}
}
