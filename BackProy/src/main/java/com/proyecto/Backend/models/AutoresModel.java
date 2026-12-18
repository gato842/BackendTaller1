package com.proyecto.Backend.models;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity 
@Setter 
@Getter 
@Table 
public class AutoresModel {
    
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column 
    Integer coda;

    @Column 
    String nombre;

    @Column 
    String ap;

    @Column 
    String am;

    @Column 
    String genero;

    @Column
    Integer estado;

    @JsonIgnore
    @ManyToMany
    @JoinTable(
        name = "texto_autor")
    private List<TextosModel> textos;
}
