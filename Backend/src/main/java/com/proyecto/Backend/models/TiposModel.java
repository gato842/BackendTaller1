package com.proyecto.Backend.models;

import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;


@Entity 
@Setter 
@Getter 
@Table(name = "Tipos")
public class TiposModel {
    
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(nullable = false, unique = true)
    Integer codtipo;

    @Column(nullable = false, length = 40)
    String nombre;

    @Column(nullable = false)
    Integer estado;

    @Column(nullable = false)
    Integer sw;

    @OneToMany
    @JoinColumn (name = "codtipo", referencedColumnName = "codtipo")
    private List<TipoTex> tipoTexes;

}
