package com.proyecto.Backend.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Entity;
import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity 
@Getter
@Setter
@Table(name="tipo_tex") 
public class TipoTex {
    
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY) 
    private Integer codtx;

    @Column(name = "docum",length=200)
    private String docum;

    @ManyToOne
    @JoinColumn(name = "codtipo", referencedColumnName = "codtipo",nullable = false)
    @JsonIgnore
    private TiposModel codtipo;

    @JsonIgnore
    @ManyToOne 
    @JoinColumn(name = "codt", referencedColumnName = "codt",nullable = false)
    private TextosModel codt;

}
