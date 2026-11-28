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
    @Column 
    Integer codtipo;

    @Column 
    String nombre;

    @Column
    Integer estado;

    @Column 
    Integer sw;

    @OneToMany
    @JoinColumn (name = "codtipo", referencedColumnName = "codtipo")
    private List<TipoTex> tipoTexes;

}
