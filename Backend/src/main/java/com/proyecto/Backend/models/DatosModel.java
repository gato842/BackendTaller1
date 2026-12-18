package com.proyecto.Backend.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity 
@Getter
@Setter 
@NoArgsConstructor
@Table(name = "datos")
public class DatosModel {

    @Id 
    @Column(name = "ci",nullable = false, unique = true)
    private Integer ci;

    @JsonIgnore
    @OneToMany(mappedBy = "ci")
    private List<MprestamoModel> dprestamo;

    @OneToOne 
    @JoinColumn(name = "codper", referencedColumnName = "codper", nullable = false, unique = true)
    private PersonaModel persona;
}