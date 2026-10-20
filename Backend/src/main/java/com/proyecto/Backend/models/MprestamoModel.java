package com.proyecto.Backend.models;

import java.util.Date;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "mprestamo")
public class MprestamoModel {
    
    @Id
    @Column(name = "codp")
    int codp;

    @Column 
    Date fecha;

    @Column
    Date fini;

    @Column 
    Date ffin;

    @Column
    int tipopres;

    @Column
    Integer estado;

     
}
