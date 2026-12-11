package com.josema.proyectojuegodecartas.services;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    public List<Mazo> getMazosPredefinidoTrue() {
        return mazorepo.findByPredefinidoTrue();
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
            if (!mazo.getPredefinido() && mazo.getCriaturas().size() < 8 && !mazo.getCriaturas().contains(criatura)
                    && this.getCosteMazo(mazo) + criatura.getCoste() <= 100) {

                mazo.agregarCriaturas(criatura);

                if (mazo.getCriaturas().size() == 8 && !this.validarMazo(mazo)) {
                    mazo.eliminarCriaturas(criatura);
                }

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

    public boolean modificarMazo(Long mazo_id, String nombreMazoNuevo, List<Long> cartaIds) {
        boolean esValido = false;

        Optional<Mazo> busquedaMazo = this.getMazoID(mazo_id);

        if (busquedaMazo.isPresent()) {
            Mazo mazo = busquedaMazo.get();
            if (!mazo.getPredefinido()) {
                List<Criatura> criaturasOriginales = new ArrayList<>(mazo.getCriaturas());

                for (Criatura criatura : criaturasOriginales) {
                    mazo.eliminarCriaturas(criatura);
                }

                if (cartaIds != null) {

                    for (Long long1 : cartaIds) {
                        Optional<Criatura> criaturaBuscada = criaturarepo.findById(long1);

                        if (criaturaBuscada.isPresent()) {
                            mazo.agregarCriaturas(criaturaBuscada.get());
                        }

                    }
                }

                if (this.validarMazo(mazo)) {
                    mazo.setNombre(nombreMazoNuevo);
                    this.guardarMazo(mazo);
                    esValido = true;
                } else {
                    for (Criatura criatura : criaturasOriginales) {
                        mazo.agregarCriaturas(criatura);
                    }
                }

            }
        }

        return esValido;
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

    @Transactional
    public void eliminarMazo(Mazo mazo) {
        if (!mazo.getPredefinido()) {

            List<Criatura> criaturabuscada = new ArrayList<>(mazo.getCriaturas());

            for (Criatura criatura : criaturabuscada) {
                mazo.eliminarCriaturas(criatura);
            }

            mazorepo.delete(mazo);
        }
    }

    public boolean validarMazo(Mazo mazo) {

        Map<String, Integer> elementos = this.criaturasElemento(mazo);

        return mazo.getCriaturas().size() == 8 && this.getCosteMazo(mazo) <= 100 && elementos.get("FUEGO") >= 2
                && elementos.get("PLANTA") >= 2 && elementos.get("AGUA") >= 2;

    }

    public void copiarMazo(Long mazoId){
        Optional<Mazo> mazoOriginal = mazorepo.findById(mazoId);

        if(mazoOriginal.isPresent()){
            Mazo mazo = mazoOriginal.get();

            Mazo mazoCopia = new Mazo();

            mazoCopia.setNombre("Copia" + mazo.getNombre());

            mazoCopia.setCriaturas(mazo.getCriaturas());

            mazoCopia.setPredefinido(mazo.getPredefinido());

            mazorepo.save(mazoCopia);
        }
    }

}
