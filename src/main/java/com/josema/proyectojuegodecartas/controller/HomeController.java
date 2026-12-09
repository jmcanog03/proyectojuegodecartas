package com.josema.proyectojuegodecartas.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;




@Controller
@RequestMapping ("/")
public class HomeController {
    

    @GetMapping("")
    public String getPaginaInicio() {
        return "inicio";
    }

    @GetMapping("reglas")
    public String getReglas() {
        return "reglas";
    }
    
    
}
