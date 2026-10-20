package com.proyecto.Backend.models;

import java.util.Date;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity 
@Getter 
@Setter 
@Table(name= "textos")
public class TextosModel {
    
    @Id 
    @Column 
    int codt;

    @Column 
    String titulo;

    @Column
    String resumen;

    @Column
    String isbn;

    @Column 
    int edicion;

    @Column 
    Date fechapub;
}
