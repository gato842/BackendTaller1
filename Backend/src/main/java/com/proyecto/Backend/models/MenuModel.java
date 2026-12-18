package com.proyecto.Backend.models;

import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter 
@Table(name = "menu")
public class MenuModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "codm")
    Integer codm;
    
    @Column(name = "nombre",nullable=false,length = 40)
    String nombre;

    @Column(name = "estado",nullable=false)
    Integer estado;

    @ManyToMany
    @JoinTable(
        name = "rolmenu",
        joinColumns = @JoinColumn(name = "codm"),
        inverseJoinColumns = @JoinColumn(name = "codr")
    )
    List<RolesModel> roles; 

    @ManyToMany
    @JoinTable(
        name = "menupro",
        joinColumns = @JoinColumn(name = "codm"),
        inverseJoinColumns = @JoinColumn(name = "codp")
    )
    List<ProcesosModel> procesos;

}
