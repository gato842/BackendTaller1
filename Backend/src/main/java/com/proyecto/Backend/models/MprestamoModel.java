package com.proyecto.Backend.models;

import java.util.Date;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(name = "mprestamo")
public class MprestamoModel {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "codp")
    Integer codp;

    @Column 
    Date fecha;

    @Column
    Date fini;

    @Column 
    Date ffin;

    @Column
    Integer tipopres;

    @Column
    Integer estado;

    @ManyToOne 
    @JoinColumn (name = "login", referencedColumnName = "login")
    private Usuario usuario;

    @ManyToOne
    @JoinColumn (name = "ci", referencedColumnName = "ci")
    private DatosModel ci;
    

    @OneToMany(mappedBy = "mprestamo")
    private List<Dprestamo> dprestamos;

    @JsonIgnore
    @OneToMany(mappedBy = "mprestamo")
    private List<MdevolModel> devoluciones;

}
