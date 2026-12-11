package com.josema.proyectojuegodecartas.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class NuevaPartidaDTO {

    @NotBlank
    @Size(max = 50)
    private String alias;

    @NotNull
    private Long mazoId;

    @NotNull
    private Integer numeroRondas;

    @AssertTrue (message = "La partida debe tener 3 , 5 o 7 rondas")

    public boolean isNumeroRondasValido() {
        boolean esValido = false;

        if (numeroRondas != null && (numeroRondas == 3 || numeroRondas == 5 || numeroRondas == 7)) {
            esValido = true;
        }

        return esValido;

    }

}
