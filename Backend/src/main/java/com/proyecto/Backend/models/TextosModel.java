package com.proyecto.Backend.models;

import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity 
@Getter 
@Setter 
@Table(name= "textos")
public class TextosModel {
    
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "codt",nullable = false, unique = true)
    Integer codt;

    @Column(nullable=false,length=150)
    String titulo;

    @Column(length = 1000)
    String resumen;

    @Column(length = 20)
    String isbn;

    @Column 
    Integer edicion;

    @Column 
    Date fechapub;

    @Column(name = "estado", nullable = false, columnDefinition = "integer default 1")
    Integer estado = 1;

    @OneToMany(mappedBy = "codt")
    private List<TipoTex> tipoTexes;

    @ManyToMany
    @JoinTable (
        name = "texto_autor",
        joinColumns = @JoinColumn(name = "codt"),
        inverseJoinColumns = @JoinColumn(name = "coda")
    )
    private List<AutoresModel> autores;

    @ManyToOne
    @JoinColumn(
        name = "coda", 
        referencedColumnName = "coda",nullable = false
    )
    private AreaModel areas;

    @ManyToOne
    @JoinColumn(name = "code", referencedColumnName = "code", nullable = false)
    private EditorialModel editorial;

    @JsonIgnore
    @OneToMany(mappedBy = "texto")
    private List<EjemplaresModel> ejemplares;

}
