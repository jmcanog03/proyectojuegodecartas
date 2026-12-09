package com.josema.proyectojuegodecartas.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.josema.proyectojuegodecartas.entities.Historial;
import java.util.List;


@Repository 
public interface HistorialRepository extends JpaRepository <Historial,Long>{
    
    List<Historial> findByRondasPartida(int rondasPartida);
}
