package com.proyecto.Backend.models;

import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter 
@Table(name = "procesos")
public class ProcesosModel {
    
    @Id
    @Column(name = "codp")
    int codp;

    @Column(name = "nombre")
    String nombre;

    @Column(name = "enlace")
    String enlace;

    @Column(name = "estado")
    Integer estado;

    @ManyToMany(mappedBy="procesos")
    List<MenuModel> menus;

}
