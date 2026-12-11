package com.josema.proyectojuegodecartas.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.josema.proyectojuegodecartas.entities.Criatura;
import com.josema.proyectojuegodecartas.entities.Elemento;

@Repository
public interface CriaturaRepository  extends JpaRepository <Criatura,Long>{
    
    @Query ("""
            SELECT c FROM Criatura c
            WHERE c.elemento = :elemento ORDER BY  c.elemento
        """)

    List<Criatura> filtrarElemento(@Param ("elemento") Elemento elemento);


    @Query ("""
        SELECT c FROM Criatura c
        ORDER BY c.elemento
    """)
    List<Criatura> obtenerCriaturas();


    @Query ("""
            SELECT c FROM Criatura c

            WHERE c.ataque > :ataque
    """)

    List<Criatura> filtroAtaqueMinimo(@Param ("ataque") Integer ataque);
}
