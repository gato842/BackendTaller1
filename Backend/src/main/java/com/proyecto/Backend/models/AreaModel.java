package com.proyecto.Backend.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter 
@Table(name = "areas")
public class AreaModel {
    
    @Id
    @Column
    int coda;

    @Column
    String nombre;

    @Column
    Integer estado;
}
