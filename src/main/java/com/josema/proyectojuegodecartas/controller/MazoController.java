package com.josema.proyectojuegodecartas.controller;

import com.josema.proyectojuegodecartas.repositories.CriaturaRepository;

import com.josema.proyectojuegodecartas.services.CriaturaService;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestParam;

import com.josema.proyectojuegodecartas.entities.Criatura;
import com.josema.proyectojuegodecartas.entities.Elemento;
import com.josema.proyectojuegodecartas.entities.Mazo;
import com.josema.proyectojuegodecartas.services.MazoService;

import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@Controller
@AllArgsConstructor
@RequestMapping("/mazos")
public class MazoController {

    private  CriaturaService criaturaserv;
    private MazoService mazoserv;



    @GetMapping("")
    public String mostrarMazos(Model model) {
        List<Mazo> listamazos = mazoserv.getMazos();
        model.addAttribute("mazos", listamazos);

        List<Mazo> mazospersonales = mazoserv.getMazosPredefinidoFalse();

        model.addAttribute("mazospersonales", mazospersonales);

        Map<Long, Map<String, Integer>> mapaelementos = new HashMap<>();
        Map<Long, Integer> mapacoste = new HashMap<>();

        for (Mazo mazo : listamazos) {

            mapaelementos.put(mazo.getId(), mazoserv.criaturasElemento(mazo));
            mapacoste.put(mazo.getId(), mazoserv.getCosteMazo(mazo));
        }

        model.addAttribute("mapaelementos", mapaelementos);

        model.addAttribute("mapacoste", mapacoste);

        return "mazos";
    }


    @GetMapping("/formulario")
    public String getFormulario(Model model) {
        model.addAttribute("mazo", new Mazo());
        model.addAttribute("criaturas", criaturaserv.obtenerCriaturas());

        return "formulario-mazo";
    }

    @PostMapping("/guardar")
    public String postGuardarMazo(@ModelAttribute Mazo mazo,@RequestParam List<Long> cartaIds) {
        
        for (Long id : cartaIds) {
            Optional<Criatura> criatura = criaturaserv.obtenerCriaturasId(id);
            if(criatura.isPresent()){
                Criatura criatura2 = criatura.get();
                mazo.agregarCriaturas(criatura2);
            }
        }

         mazoserv.guardarMazo(mazo);

        
        return "redirect:/mazos";
    }
    
    

}
