package com.josema.proyectojuegodecartas.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.josema.proyectojuegodecartas.entities.Mazo;

import lombok.AllArgsConstructor;
import java.util.List;


@Repository

public interface MazoRepository extends JpaRepository <Mazo,Long>{

    List<Mazo> findByPredefinidoFalse();

    List<Mazo> findByPredefinidoTrue();
}
