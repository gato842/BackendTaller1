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
    @Column(name = "codper")
    Integer codper;

    @Column(name = "nombre")
    String nombre;

    @Column(name = "ap")
    String ap;

    @Column(name = "am")
    String am;

    @Column(name = "genero")
    String genero;

    @Column(name = "estado")
    Integer estado;

    @Column(name = "tipoper")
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
