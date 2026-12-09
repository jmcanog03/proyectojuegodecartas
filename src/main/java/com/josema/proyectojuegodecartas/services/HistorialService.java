package com.josema.proyectojuegodecartas.services;

import java.util.List;

import org.springframework.stereotype.Service;

import com.josema.proyectojuegodecartas.entities.Historial;
import com.josema.proyectojuegodecartas.repositories.HistorialRepository;

import lombok.AllArgsConstructor;

@Service 
@AllArgsConstructor 
public class HistorialService {
    
    private HistorialRepository historiarepo;

    public void guardarHistorial(Historial historial){

        historiarepo.save(historial);
    }

    public List<Historial> getHistorial(){
       return historiarepo.findAll();
    }


    public List<Historial> getFiltroRondas(int rondasPartida){
        return historiarepo.findByRondasPartida(rondasPartida);
    }
    
}
