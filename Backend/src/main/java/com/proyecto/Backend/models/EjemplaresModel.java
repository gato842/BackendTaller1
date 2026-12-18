package com.proyecto.Backend.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Getter;
import lombok.Setter;

@Entity 
@Getter
@Setter
@Table(name = "ejemplares")
public class EjemplaresModel {
    
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "codinv",nullable=false, unique=true)
    Integer codinv;

    @Column(nullable=false)
    Integer estado;

    @Column(nullable=false)
    Integer disponible;

    @JsonIgnore
    @OneToMany(mappedBy = "ejemplar")
    private List<Dprestamo> prestamos;

    @ManyToOne
    @JoinColumn(name = "anula", referencedColumnName = "login")
    private Usuario anula;

    @ManyToOne
    @JoinColumn(name = "registra", referencedColumnName = "login",nullable=false)
    private Usuario registra;

    @ManyToOne
    @JoinColumn (name = "codt", referencedColumnName = "codt",nullable=false)
    private TextosModel texto;

    @JsonIgnore
    @OneToMany(mappedBy = "ejemplar")
    private List<Ddevol> devoluciones;
}
