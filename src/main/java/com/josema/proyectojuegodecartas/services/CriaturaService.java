package com.josema.proyectojuegodecartas.services;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.josema.proyectojuegodecartas.entities.Criatura;
import com.josema.proyectojuegodecartas.entities.Elemento;
import com.josema.proyectojuegodecartas.repositories.CriaturaRepository;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class CriaturaService {

    private CriaturaRepository criaturarepo;

    public List<Criatura> obtenerCriaturas() {
        return criaturarepo.obtenerCriaturas();
    }

    public Optional<Criatura> obtenerCriaturasId(Long id){

        return criaturarepo.findById(id);
    }

    public List<Criatura> filtrarPorElemento(Elemento elemento) {
        List<Criatura> listavacia = new ArrayList<>();

        if (elemento == null) {
            return listavacia;
        }

        return criaturarepo.filtrarElemento(elemento);
    }

    public void guardarCriatura(Criatura criatura){
        criaturarepo.save(criatura);
    }
    

}
