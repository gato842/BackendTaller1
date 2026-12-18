package com.proyecto.Backend.models;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.proyecto.Backend.enumeration.RolE;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name = "usuario")
public class Usuario implements UserDetails {
    
    @Id
    @Column(name = "login",unique=true,nullable=false, length = 15)
    String username;

    @JsonIgnore
    @Column(name= "password",length=200,nullable=false)
    String password;

    @Column(name = "estado",nullable=false)
    Integer estado;

    @JsonIgnore 
    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "codper", referencedColumnName = "codper")
    private PersonaModel persona;

    @JsonIgnore 
    @ManyToMany
    @JoinTable(
        name = "rolusu",
        joinColumns = @JoinColumn(name = "login"),
        inverseJoinColumns = @JoinColumn(name = "codr")
    )
    private List<RolesModel> roles;

    @JsonIgnore
    @OneToMany(
        mappedBy = "usuario",
        fetch = FetchType.LAZY
    )
    private List<MprestamoModel> prestamos;

    @JsonIgnore
    @OneToMany(
        mappedBy = "anula",
        fetch = FetchType.LAZY
    )
    private List<EjemplaresModel> anula;

    @JsonIgnore
    @OneToMany(
        mappedBy = "registra",
        fetch = FetchType.LAZY
    )
    private List<EjemplaresModel> registra;
   
private boolean enabled = true;

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return roles == null ? List.of() : roles.stream()
                .filter(role -> role.getEstado() != null && role.getEstado() == 1)
                .map(role -> new SimpleGrantedAuthority(role.getNombre()))
                .toList();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return this.enabled;
    }



}
