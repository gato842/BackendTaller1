package com.proyecto.Backend.models;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter 
@Table(name = "areas")
public class AreaModel {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column
    Integer coda;

    @Column
    String nombre;

    @Column
    Integer estado;

    @JsonIgnore
    @OneToMany(
        mappedBy = "areas"
    )
    private List<TextosModel> textos;

}
