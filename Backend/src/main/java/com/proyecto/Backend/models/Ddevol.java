package com.proyecto.Backend.models;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Getter;
import lombok.Setter;

@Entity 
@Getter
@Setter
@Table (name="ddevol")
public class Ddevol {
    
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Integer coddv;

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "codinv", referencedColumnName = "codinv",nullable=false)
    private EjemplaresModel ejemplar;

    @ManyToOne 
    @JoinColumn (name = "codd", referencedColumnName = "codd",nullable=false)
    private MdevolModel mdevol;
}
