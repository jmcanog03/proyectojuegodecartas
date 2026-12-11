package com.josema.proyectojuegodecartas.entities;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Entity
@Data 
@Table (name = "historial")
@AllArgsConstructor
@NoArgsConstructor
@Builder 
public class Historial {

    @Id 
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank 
    private String alias;

    @Builder.Default
    @NotNull 
    private LocalDateTime fechaHora = LocalDateTime.now();

    @NotBlank
    private String mazoJugador;

    @NotBlank 
    private String mazoRival;

  
    private int rondasPartida;

    private int rondasGanadasJugador;

 
    private int rondasGanadasOrdenador;

    
    private int rondasEmpatadas;

    @NotNull 
    @Enumerated (EnumType.STRING)
    private Resultado resultado;
}
