package com.proyecto.Backend.models;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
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
    @Column(nullable = false, unique = true)
    Integer coda;

    @Column(nullable = false, length = 60)
    String nombre;

    @Column(length = 40)
    String ap;

    @Column(length = 40)
    String am;

    @Column(length = 1)
    String genero;

    @Column(nullable=false)
    Integer estado;

    @JsonIgnore
    @ManyToMany(mappedBy = "autores")
    private List<TextosModel> textos;
}
