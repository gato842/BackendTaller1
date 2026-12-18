package com.proyecto.Backend.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(name = "dprestamo")
public class Dprestamo {
    
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer coddp;

    @Column(name = "estado",nullable=false)
    private Integer estado;

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "codinv", referencedColumnName = "codinv",nullable=false)
    private EjemplaresModel ejemplar;

    @ManyToOne 
    @JoinColumn(name = "codp", referencedColumnName = "codp",nullable=false)
    private MprestamoModel mprestamo;
}

