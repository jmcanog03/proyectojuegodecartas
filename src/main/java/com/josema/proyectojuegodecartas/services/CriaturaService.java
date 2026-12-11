package com.josema.proyectojuegodecartas.services;

import java.io.IOException;
import java.lang.foreign.Linker.Option;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.josema.proyectojuegodecartas.entities.Criatura;
import com.josema.proyectojuegodecartas.entities.Elemento;
import com.josema.proyectojuegodecartas.entities.Mazo;
import com.josema.proyectojuegodecartas.repositories.CriaturaRepository;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class CriaturaService {

    private CriaturaRepository criaturarepo;

    public List<Criatura> obtenerCriaturas() {
        return criaturarepo.obtenerCriaturas();
    }

    public Optional<Criatura> obtenerCriaturasId(Long id) {

        return criaturarepo.findById(id);
    }

    public List<Criatura> filtrarPorElemento(Elemento elemento) {
        List<Criatura> listavacia = new ArrayList<>();

        if (elemento == null) {
            return listavacia;
        }

        return criaturarepo.filtrarElemento(elemento);
    }

    public void guardarCriatura(Criatura criatura) {
        criaturarepo.save(criatura);
    }

    @Transactional
    public void eliminarCriatura(Long id) {

        Optional<Criatura> criaturabuscada = criaturarepo.findById(id);

        if (criaturabuscada.isPresent()) {
            Criatura criatura = criaturabuscada.get();

            List<Mazo> mazos = new ArrayList<>(criatura.getMazos());

            for (Mazo mazo : mazos) {
                mazo.eliminarCriaturas(criatura);
            }

            criaturarepo.delete(criatura);
        }

    }

    public void editarCriatura(Criatura criatura, MultipartFile imagenArchivo) {

        Optional<Criatura> criaturabuscada = this.obtenerCriaturasId(criatura.getId());

        if (criaturabuscada.isPresent()) {
            Criatura criatura2 = criaturabuscada.get();

            criatura2.setAtaque(criatura.getAtaque());
            criatura2.setDefensa(criatura.getDefensa());
            criatura2.setElemento(criatura.getElemento());
            criatura2.setNombre(criatura.getNombre());

            if (!imagenArchivo.isEmpty()) {
                String nombreimagen = imagenArchivo.getOriginalFilename();
                Path ruta = Paths.get("src/main/resources/static/img/criaturas");
                Path rutaImagen = ruta.resolve(nombreimagen);

                try {
                    Files.copy(imagenArchivo.getInputStream(), rutaImagen, StandardCopyOption.REPLACE_EXISTING);
                } catch (IOException e) {
                    e.printStackTrace();
                }

                criatura2.setImagen("/img/criaturas/" + nombreimagen);
            }

            criaturarepo.save(criatura2);
        }
    }

    public List<Criatura> filtrarAtaqueMinimo(Integer ataque){
        return criaturarepo.filtroAtaqueMinimo(ataque);
    }

}
