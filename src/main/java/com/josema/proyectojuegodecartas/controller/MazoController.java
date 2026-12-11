package com.josema.proyectojuegodecartas.controller;

import com.josema.proyectojuegodecartas.repositories.CriaturaRepository;

import com.josema.proyectojuegodecartas.services.CriaturaService;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.fasterxml.jackson.annotation.JsonCreator.Mode;
import com.josema.proyectojuegodecartas.entities.Criatura;
import com.josema.proyectojuegodecartas.entities.Elemento;
import com.josema.proyectojuegodecartas.entities.Mazo;
import com.josema.proyectojuegodecartas.services.MazoService;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@Controller
@AllArgsConstructor
@RequestMapping("/mazos")
public class MazoController {

    private CriaturaService criaturaserv;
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
    public String postGuardarMazo(@Valid @ModelAttribute Mazo mazo, BindingResult result,
            @RequestParam List<Long> cartaIds,
            RedirectAttributes redirect, Model model) {

        if (result.hasErrors()) {
            model.addAttribute("cartaIds", cartaIds);
            model.addAttribute("criaturas", criaturaserv.obtenerCriaturas());
            return "formulario-mazo";

        }

        for (Long id : cartaIds) {
            Optional<Criatura> criatura = criaturaserv.obtenerCriaturasId(id);
            if (criatura.isPresent()) {
                Criatura criatura2 = criatura.get();
                mazo.agregarCriaturas(criatura2);
            }
        }

        if (mazoserv.validarMazo(mazo)) {
            mazoserv.guardarMazo(mazo);
        } else {
            model.addAttribute("mensaje", "Sigue las reglas para poder guardar el mazo");
            model.addAttribute("mazo", mazo);
            model.addAttribute("criaturas", criaturaserv.obtenerCriaturas());
            return "formulario-mazo";

        }

        return "redirect:/mazos";
    }

    @PostMapping("/{idMazo}/eliminar/cartas/{idCriatura}")
    public String postEliminarCriaturaMazo(@PathVariable Long idMazo, @PathVariable Long idCriatura) {

        mazoserv.eliminarCriaturaMazo(idMazo, idCriatura);

        return "redirect:/mazos";
    }

    @PostMapping("/eliminar/{id}")
    public String postEliminarMazo(@PathVariable Long id) {

        Optional<Mazo> mazobuscado = mazoserv.getMazoID(id);

        if (mazobuscado.isPresent()) {
            Mazo mazo = mazobuscado.get();
            mazoserv.eliminarMazo(mazo);
        }

        return "redirect:/mazos";
    }

    @GetMapping("/editar/{id}")
    public String getEditarMazo(@PathVariable Long id, Model model) {

        Optional<Mazo> mazobuscado = mazoserv.getMazoID(id);

        if (mazobuscado.isPresent()) {
            Mazo mazo = mazobuscado.get();
            if (!mazo.getPredefinido()) {
                model.addAttribute("criaturas", criaturaserv.obtenerCriaturas());
                model.addAttribute("mazo", mazo);
            } else {
                return "redirect:/mazos";
            }

        } else {
            return "redirect:/mazos";
        }

        return "formulario-mazo";

    }

    @PostMapping("/editar")
    public String postEditarMazo(@Valid @ModelAttribute Mazo mazo, BindingResult result,
            @RequestParam(required = false) List<Long> cartaIds,
            RedirectAttributes redirect, Model model) {

        if (result.hasErrors()) {
            model.addAttribute("mazo", mazo);
            model.addAttribute("cartaIds", cartaIds);
            model.addAttribute("criaturas", criaturaserv.obtenerCriaturas());
            return "formulario-mazo";

        }

        if (mazoserv.modificarMazo(mazo.getId(), mazo.getNombre(), cartaIds)) {
            redirect.addFlashAttribute("mensaje", "Edicion correcta");
        } else {
            model.addAttribute("mensaje", "Sigue las reglas del mazo");
            model.addAttribute("criaturas", criaturaserv.obtenerCriaturas());
            model.addAttribute("mazo",mazo);
            model.addAttribute("cartaIds", cartaIds);


            return "formulario-mazo";
        }

        return "redirect:/mazos";
    }


     @PostMapping("/copiar")
    public String postCopiar(@RequestParam (required = true) Long mazoId) {
    

        if(mazoId != null){
            mazoserv.copiarMazo(mazoId);
        }

   
    
        return "redirect:/mazos";
    }

}
