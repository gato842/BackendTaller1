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
@Getter
@Setter 
@Table(name = "rol")
public class RolesModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "codr")
    Integer codr;

    @Column(name = "nombre",nullable=false,length = 40)
    String nombre;

    @Column(name = "estado",nullable=false)
    Integer estado;
    
    @JsonIgnore 
    @ManyToMany(mappedBy = "roles")
    List<Usuario> usuarios;

    @JsonIgnore
    @ManyToMany(mappedBy = "roles")
    List<MenuModel> menus;

}
