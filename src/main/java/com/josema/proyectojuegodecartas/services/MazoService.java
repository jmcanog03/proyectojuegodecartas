package com.josema.proyectojuegodecartas.services;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.josema.proyectojuegodecartas.entities.Criatura;
import com.josema.proyectojuegodecartas.entities.Elemento;
import com.josema.proyectojuegodecartas.entities.Mazo;
import com.josema.proyectojuegodecartas.repositories.CriaturaRepository;
import com.josema.proyectojuegodecartas.repositories.MazoRepository;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class MazoService {

    private MazoRepository mazorepo;
    private CriaturaRepository criaturarepo;

    public List<Mazo> getMazos() {

        return mazorepo.findAll();
    }

    public Optional<Mazo> getMazoID(Long id) {

        return mazorepo.findById(id);

    }

    public List<Mazo> getMazosPredefinidoFalse() {
        return mazorepo.findByPredefinidoFalse();
    }

    public Mazo guardarMazo(Mazo mazo) {
        return mazorepo.save(mazo);
    }

    public void guardarCriaturaMazo(Long mazo_id, Long criatura_id) {
        Optional<Mazo> busquedaMazo = this.getMazoID(mazo_id);
        Optional<Criatura> busquedaCriatura = criaturarepo.findById(criatura_id);

        if (busquedaMazo.isPresent() && busquedaCriatura.isPresent()) {
            Mazo mazo = busquedaMazo.get();
            Criatura criatura = busquedaCriatura.get();
            if (!mazo.getPredefinido()) {
                mazo.agregarCriaturas(criatura);
                this.guardarMazo(mazo);
            }

        }
    }

    public void eliminarCriaturaMazo(Long mazo_id, Long criatura_id) {
        Optional<Mazo> busquedaMazo = this.getMazoID(mazo_id);
        Optional<Criatura> busquedaCriatura = criaturarepo.findById(criatura_id);

        if (busquedaMazo.isPresent() && busquedaCriatura.isPresent()) {
            Mazo mazo = busquedaMazo.get();
            Criatura criatura = busquedaCriatura.get();
            if (!mazo.getPredefinido()) {
                mazo.eliminarCriaturas(criatura);
                this.guardarMazo(mazo);
            }

        }
    }

    public void modificarMazo(Long mazo_id, String nombreMazoNuevo) {
        Optional<Mazo> busquedaMazo = this.getMazoID(mazo_id);

        if (busquedaMazo.isPresent()) {
            Mazo mazo = busquedaMazo.get();
            if (!mazo.getPredefinido()) {
                mazo.setNombre(nombreMazoNuevo);
                this.guardarMazo(mazo);
            }
        }
    }

    public Map<String, Integer> criaturasElemento(Mazo mazo) {

        Map<String, Integer> mapaElementos = new HashMap<>();
        Integer fuego = 0;
        Integer agua = 0;
        Integer planta = 0;

        for (Criatura criatura : mazo.getCriaturas()) {

            if (criatura.getElemento() == Elemento.FUEGO) {
                fuego += 1;
            }

            else if (criatura.getElemento() == Elemento.AGUA) {
                agua += 1;

            } else {
                planta += 1;
            }

        }

        mapaElementos.put("FUEGO", fuego);
        mapaElementos.put("PLANTA", planta);
        mapaElementos.put("AGUA", agua);

        return mapaElementos;
    }

    public Integer getCosteMazo(Mazo mazo) {

        Integer total = 0;

        for (Criatura criatura : mazo.getCriaturas()) {

            total += criatura.getCoste();
        }

        return total;

    }

    public void eliminarMazo(Mazo mazo){
        if(!mazo.getPredefinido()){
            mazorepo.delete(mazo);
        }
    }

}
