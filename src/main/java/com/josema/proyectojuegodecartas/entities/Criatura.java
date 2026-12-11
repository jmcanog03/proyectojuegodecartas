package com.josema.proyectojuegodecartas.entities;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;


@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "criatura")
public class Criatura {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String codigo;

    @NotBlank
    @Size (max = 100)
    @Column(unique = true)
    private String nombre;

    @Min(value = 1)
    @Max(value = 10)
    @NotNull
    private Integer ataque;

    @Min(value = 1)
    @Max(value = 10)
    @NotNull
    private Integer defensa;

    private String imagen;

    @ManyToMany (mappedBy = "criaturas")
    
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<Mazo> mazos = new ArrayList<>();
    
    @NotNull 
    @Enumerated (EnumType.STRING)
    private  Elemento elemento;


    public Integer getCoste() {

        Integer ataque = getAtaque();
        Integer defensa = getDefensa();

        if (ataque != null && defensa != null) {
            return ataque + defensa;
        }

        return null;
    }

    


    



}
