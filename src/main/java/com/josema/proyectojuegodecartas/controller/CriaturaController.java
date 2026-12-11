package com.josema.proyectojuegodecartas.controller;

import java.io.IOException;
import java.io.InputStream;
import java.lang.ProcessBuilder.Redirect;
import java.lang.annotation.ElementType;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.RequestMapping;

import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.josema.proyectojuegodecartas.entities.Criatura;
import com.josema.proyectojuegodecartas.entities.Elemento;
import com.josema.proyectojuegodecartas.repositories.CriaturaRepository;
import com.josema.proyectojuegodecartas.services.CriaturaService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@Controller
@AllArgsConstructor
@RequestMapping("/cartas")
public class CriaturaController {
    private CriaturaService criaserv;

    @GetMapping("")
    public String filtrarElemento(@RequestParam(required = false) String tipo, @RequestParam (required = false) Integer ataque ,Model model) {
        model.addAttribute("tipo", tipo);

        List<Criatura> criaturas = criaserv.filtrarAtaqueMinimo(ataque);

        if(ataque != null){
            model.addAttribute("criaturas", criaturas);
        }

        if (tipo == null) {
            model.addAttribute("criaturas", criaserv.obtenerCriaturas());
            return "cartas";
        }

        model.addAttribute("criaturas", criaserv.filtrarPorElemento(Elemento.valueOf(tipo.toUpperCase())));
        return "cartas";

    }

   
    

    @GetMapping("/formulario")
    public String getFormularioCriaturas(Model model) {
        model.addAttribute("criatura", new Criatura());
        return "formulario-carta";
    }

    @PostMapping("/guardar")
    public String postGuardar(@Valid @ModelAttribute("criatura") Criatura criatura, BindingResult result, Model model,
            @RequestParam("imagenArchivo") MultipartFile imagenArchivo,
            RedirectAttributes redirect) throws IOException {

        if (result.hasErrors()) {

            model.addAttribute("criatura", criatura);
            return "formulario-carta";
        }

        if (!imagenArchivo.isEmpty()) {
            String nombreimagen = imagenArchivo.getOriginalFilename();
            Path ruta = Paths.get("src/main/resources/static/img/criaturas");
            Path rutaImagen = ruta.resolve(nombreimagen);

            try {
                Files.copy(imagenArchivo.getInputStream(), rutaImagen, StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException e) {
                e.printStackTrace();
                redirect.addFlashAttribute("mensaje", "Error al guardar la imagen");
                return "redirect:/formulario";
            }

            criatura.setImagen("/img/criaturas/" + nombreimagen);

        }

        criaserv.guardarCriatura(criatura);

        return "redirect:/cartas";
    }

    @PostMapping("/eliminar/{criaturaID}")
    public String eliminarCriatura(@PathVariable Long criaturaID) {

        criaserv.eliminarCriatura(criaturaID);

        return "redirect:/cartas";
    }

    @GetMapping("/editar/{id}")
    public String getEditarCriaturas(@PathVariable Long id, Model model) {

        Optional<Criatura> criaturabuscada = criaserv.obtenerCriaturasId(id);

        if (criaturabuscada.isPresent()) {
            model.addAttribute("criatura", criaturabuscada.get());
        } else {
            return "redirect:/cartas";
        }

        return "formulario-carta";
    }

    @PostMapping("/editar")
    public String postEditarCriaturas(@Valid @ModelAttribute Criatura criatura, BindingResult result,
            @RequestParam MultipartFile imagenArchivo, Model model) {

        if (result.hasErrors()) {
            return "formulario-carta";
        }

        criaserv.editarCriatura(criatura, imagenArchivo);

        return "redirect:/cartas";
    }

    

}
