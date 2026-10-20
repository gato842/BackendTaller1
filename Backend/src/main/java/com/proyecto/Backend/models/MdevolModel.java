package com.proyecto.Backend.models;

import java.util.Date;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name="mdevol")
public class MdevolModel {
    
    @Id 
    @Column 
    int codd;

    @Column
    Date fecha;
    
}
