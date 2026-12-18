package com.proyecto.Backend.models;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter 
@Table(name = "telefonos")
public class TelefonosModel {
    @Id 
    @Column(name = "numero",nullable = false, unique = true)
    Integer numero;

    @JsonIgnore
    @ManyToOne(optional = false)
    @JoinColumn(name = "codper", referencedColumnName = "codper", nullable = false)
    private PersonaModel persona;

}
