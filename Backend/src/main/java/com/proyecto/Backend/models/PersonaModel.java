package com.proyecto.Backend.models;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(name = "persona")
public class PersonaModel {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "codper",nullable = false, unique = true)
    Integer codper;

    @Column(name = "nombre",nullable = false, length = 60)
    String nombre;

    @Column(name = "ap",length = 40)
    String ap;

    @Column(name = "am",length = 40)
    String am;

    @Column(name = "genero",nullable = false,length = 1)
    String genero;

    @Column(name = "estado",nullable = false)
    Integer estado;

    @Column(name = "tipoper",nullable = false,length = 1)
    String tipoper;

    @Column(name = "foto")
    String foto;

    @OneToOne(mappedBy = "persona")
    private Usuario usuario;

    @JsonIgnore
    @OneToOne(mappedBy = "persona")
    private DatosModel datos;

    @JsonIgnore
    @OneToMany(mappedBy = "persona")
    private List<TelefonosModel> telefonos;

}
