package com.josema.proyectojuegodecartas.entities;

import java.time.LocalDateTime;
import java.util.ArrayList;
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
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Builder 
@Table (name = "mazo")
public class Mazo {
    
    @Id 
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank 
    private String nombre;

    @Column(unique = true)
    private String codigo;

    @NotNull 
    private Boolean predefinido = false;
    

    // @Builder.Default
    // @NotNull
    // @Column (nullable = true)
    // private LocalDateTime fechaCreacion = LocalDateTime.now();


    @ManyToMany  
    @JoinTable (
        name = "mazo_criatura",
        joinColumns = @JoinColumn(name = "mazo_id"),
        inverseJoinColumns = @JoinColumn (name = "criatura_id")
    )

    
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<Criatura> criaturas = new ArrayList<>();


    public void agregarCriaturas(Criatura criatura){

        if (criatura !=null && !criaturas.contains(criatura)){
            criaturas.add(criatura);
        }

        if(criatura !=null && !criatura.getMazos().contains(this)){
            criatura.getMazos().add(this);
        }
        
    }

    public void eliminarCriaturas(Criatura criatura){

        if (criatura !=null && criaturas.contains(criatura) ){
            criaturas.remove(criatura);
        }

        if(criatura !=null && criatura.getMazos() !=null){
            criatura.getMazos().remove(this);
        }
        
    }
    
}


