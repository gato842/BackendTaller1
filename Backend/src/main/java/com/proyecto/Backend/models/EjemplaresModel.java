package com.proyecto.Backend.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity 
@Table(name = "ejemplares")
public class EjemplaresModel {
    
    @Id 
    @Column 
    int condinv;

    @Column
    Integer estado;

    @Column 
    Integer disponible;
}
