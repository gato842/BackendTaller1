package com.proyecto.Backend.models;

import java.util.Date;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(name="mdevol")
public class MdevolModel {
    
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column
    Integer codd;

    @Column
    Date fecha;

    @Column()
    int estado;

    @OneToMany(mappedBy = "mdevol")
    private List<Ddevol> detalles;

    @JsonIgnore
    @ManyToOne
    @JoinColumn (name = "codp", referencedColumnName = "codp")
    private MprestamoModel mprestamo;

    @ManyToOne
    @JoinColumn(name = "login", referencedColumnName = "login")
    private Usuario usuario;

}
