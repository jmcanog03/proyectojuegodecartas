package com.josema.proyectojuegodecartas.controller;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Random;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.RequestMapping;

import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestParam;

import com.josema.proyectojuegodecartas.dto.NuevaPartidaDTO;
import com.josema.proyectojuegodecartas.entities.Criatura;
import com.josema.proyectojuegodecartas.entities.Elemento;
import com.josema.proyectojuegodecartas.entities.Historial;
import com.josema.proyectojuegodecartas.entities.Mazo;
import com.josema.proyectojuegodecartas.entities.Resultado;
import com.josema.proyectojuegodecartas.services.HistorialService;
import com.josema.proyectojuegodecartas.services.MazoService;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@Controller
@RequestMapping("/partida")
@AllArgsConstructor

public class PartidaController {

    private MazoService mazoService;
    private HistorialService historiaserv;

    @GetMapping("")
    public String getPartidaNueva(Model model) {

        List<Mazo> listaMazos = mazoService.getMazosPredefinidoFalse();

        model.addAttribute("mazos", listaMazos);

        model.addAttribute("nuevapartidadto", new NuevaPartidaDTO());
        return "nueva-partida";
    }

    @PostMapping("/iniciar")
    public String postIniciarPartida(@Valid @ModelAttribute("nuevapartidadto") NuevaPartidaDTO nuevapartidadto2,
            BindingResult result, Model model, HttpSession httpSession) {

        List<Mazo> listaMazos = mazoService.getMazosPredefinidoFalse();
        if (result.hasErrors()) {
            model.addAttribute("mazos", listaMazos);
            return "nueva-partida";
        }

        Optional<Mazo> mazobuscado = mazoService.getMazoID(nuevapartidadto2.getMazoId());

        if (mazobuscado.isPresent()) {
            Mazo mazo = mazobuscado.get();

            if (!mazo.getPredefinido()) {
                httpSession.setAttribute("alias", nuevapartidadto2.getAlias());
                httpSession.setAttribute("mazo", mazo);
                httpSession.setAttribute("numeroRondas", nuevapartidadto2.getNumeroRondas());

                List<Criatura> criaturas = new ArrayList<>(mazo.getCriaturas());

                Collections.shuffle(criaturas);

                List<Criatura> manoJugador = new ArrayList<>(criaturas.subList(0, 3));

                httpSession.setAttribute("manoJugador", manoJugador);

                List<Criatura> reservaJugador = new ArrayList<>(criaturas.subList(3, criaturas.size()));

                httpSession.setAttribute("reservaJugador", reservaJugador);

                List<Mazo> listaMazosPredefinidos = mazoService.getMazosPredefinidoTrue();

                if (listaMazosPredefinidos.isEmpty()) {

                    model.addAttribute("mensaje", "La lista de los mazos predefinidos esta vacia");

                    model.addAttribute("mazos", listaMazos);

                    return "nueva-partida";
                }

                Random random = new Random();

                int indice = random.nextInt(listaMazosPredefinidos.size());

                Mazo mazoOrdenador = listaMazosPredefinidos.get(indice);

                httpSession.setAttribute("mazoOrdenador", mazoOrdenador);

                List<Criatura> craiturasMazoOrdenador = new ArrayList<>(mazoOrdenador.getCriaturas());

                Collections.shuffle(craiturasMazoOrdenador);

                List<Criatura> manoOrdenador = new ArrayList<>(craiturasMazoOrdenador.subList(0, 3));

                httpSession.setAttribute("manoOrdenador", manoOrdenador);

                List<Criatura> reservaOrdenador = new ArrayList<>(
                        craiturasMazoOrdenador.subList(3, craiturasMazoOrdenador.size()));

                httpSession.setAttribute("reservaOrdenador", reservaOrdenador);

                httpSession.setAttribute("rondasGanadasJugador", 0);
                httpSession.setAttribute("rondasGanadasOrdenador", 0);
                httpSession.setAttribute("rondasEmpatadas", 0);

                httpSession.setAttribute("rondaActual", 1);

                List<String> listaResultado = new ArrayList<>();

                httpSession.setAttribute("resultadosRondas", listaResultado);
            } else {
                return "redirect:/mazos";
            }

        } else {
            return "redirect:/mazos";
        }

        return "combate";

    }

    @PostMapping("/jugar")
    public String postJugarPartida(@RequestParam Long cartaId, HttpSession httpSession) {
        int rondaActual = (int) httpSession.getAttribute("rondaActual");
        int numeroRondas = (int) httpSession.getAttribute("numeroRondas");

        if (numeroRondas < rondaActual) {
            return "redirect:/partida/resultado";
        }

        List<Criatura> criaturasJugador = (List<Criatura>) httpSession.getAttribute("manoJugador");
        List<Criatura> criaturasOrdenador = (List<Criatura>) httpSession.getAttribute("manoOrdenador");

        Criatura criaturaEncontrada = null;

        for (Criatura criatura : criaturasJugador) {

            if (criatura.getId().equals(cartaId)) {

                criaturaEncontrada = criatura;
            }
        }

        if (criaturaEncontrada == null) {
            return "combate";
        }

        httpSession.setAttribute("ultimaCartaJugador", criaturaEncontrada);

        criaturasJugador.remove(criaturaEncontrada);

        Random random = new Random();

        int indice = random.nextInt(criaturasOrdenador.size());

        Criatura criaturaOrdenador = criaturasOrdenador.get(indice);

        httpSession.setAttribute("ultimaCartaOrdenador", criaturaOrdenador);

        criaturasOrdenador.remove(criaturaOrdenador);

        int puntuacionJugador = criaturaEncontrada.getAtaque() + criaturaEncontrada.getDefensa();
        int puntuacionOrdenador = criaturaOrdenador.getAtaque() + criaturaOrdenador.getDefensa();

        int bonusJugador = 0;
        int bonusOrdenador = 0;

        if (criaturaEncontrada.getElemento() == Elemento.FUEGO && criaturaOrdenador.getElemento() == Elemento.PLANTA) {

            bonusJugador = 3;
        }

        if (criaturaEncontrada.getElemento() == Elemento.PLANTA && criaturaOrdenador.getElemento() == Elemento.AGUA) {

            bonusJugador = 3;
        }

        if (criaturaEncontrada.getElemento() == Elemento.AGUA && criaturaOrdenador.getElemento() == Elemento.FUEGO) {

            bonusJugador = 3;
        }

        // ORDERNADOR

        if (criaturaEncontrada.getElemento() == Elemento.PLANTA && criaturaOrdenador.getElemento() == Elemento.FUEGO) {

            bonusOrdenador = 3;
        }

        if (criaturaEncontrada.getElemento() == Elemento.AGUA && criaturaOrdenador.getElemento() == Elemento.PLANTA) {

            bonusOrdenador = 3;
        }

        if (criaturaEncontrada.getElemento() == Elemento.FUEGO && criaturaOrdenador.getElemento() == Elemento.AGUA) {

            bonusOrdenador = 3;
        }

        puntuacionJugador += bonusJugador;
        puntuacionOrdenador += bonusOrdenador;

        int rondasGanadasJugador = (int) httpSession.getAttribute("rondasGanadasJugador");
        int rondasGanadasOrdenador = (int) httpSession.getAttribute("rondasGanadasOrdenador");
        int rondasEmpatadas = (int) httpSession.getAttribute("rondasEmpatadas");
        List<Criatura> reservaJugador = (List<Criatura>) httpSession.getAttribute("reservaJugador");
        List<Criatura> reservaOrdenador = (List<Criatura>) httpSession.getAttribute("reservaOrdenador");

        String resultadoRonda = "";

        if (puntuacionJugador > puntuacionOrdenador) {
            rondasGanadasJugador += 1;
            resultadoRonda = "GANADA";
        } else if (puntuacionJugador < puntuacionOrdenador) {
            rondasGanadasOrdenador += 1;
            resultadoRonda = "PERDIDA";
        } else {
            rondasEmpatadas += 1;
            resultadoRonda = "EMPATE";
        }

        List<String> resultadosRondas = (List<String>) httpSession.getAttribute("resultadosRondas");

        resultadosRondas.add(resultadoRonda);

        httpSession.setAttribute("resultadosRondas", resultadosRondas);

        httpSession.setAttribute("resultadoRonda", resultadoRonda);

        httpSession.setAttribute("rondasGanadasJugador", rondasGanadasJugador);
        httpSession.setAttribute("rondasGanadasOrdenador", rondasGanadasOrdenador);
        httpSession.setAttribute("rondasEmpatadas", rondasEmpatadas);

        if (!reservaJugador.isEmpty()) {
            Criatura criatura = reservaJugador.remove(0);
            criaturasJugador.add(criatura);
        }

        if (!reservaOrdenador.isEmpty()) {
            Criatura criatura = reservaOrdenador.remove(0);
            criaturasOrdenador.add(criatura);
        }

        rondaActual += 1;

        httpSession.setAttribute("rondaActual", rondaActual);
        httpSession.setAttribute("manoJugador", criaturasJugador);
        httpSession.setAttribute("manoOrdenador", criaturasOrdenador);
        httpSession.setAttribute("reservaOrdenador", reservaOrdenador);
        httpSession.setAttribute("reservaJugador", reservaJugador);

        Resultado resultado;

        if (rondaActual == numeroRondas + 1) {

            if (rondasGanadasJugador > rondasGanadasOrdenador) {
                resultado = Resultado.VICTORIA;
            } else if (rondasGanadasOrdenador > rondasGanadasJugador) {
                resultado = Resultado.DERROTA;

            } else {
                resultado = Resultado.EMPATE;
            }

            String alias = (String) httpSession.getAttribute("alias");
            Mazo mazoJugador = (Mazo) httpSession.getAttribute("mazo");
            Mazo mazoOrdenador = (Mazo) httpSession.getAttribute("mazoOrdenador");

            httpSession.setAttribute("resultadoFinal", resultado);

            Historial historial = Historial.builder().alias(alias).mazoJugador(mazoJugador.getNombre())
                    .mazoRival(mazoOrdenador.getNombre())
                    .rondasPartida(numeroRondas).rondasGanadasJugador(rondasGanadasJugador)
                    .rondasGanadasOrdenador(rondasGanadasOrdenador).rondasEmpatadas(rondasEmpatadas)
                    .resultado(resultado).build();

            historiaserv.guardarHistorial(historial);

            return "redirect:/partida/resultado";

        }

        return "combate";
    }

    @GetMapping("/resultado")
    public String getResultado() {
        return "resultado";
    }

    @GetMapping("/historial")
    public String getHistorial(Model model, @RequestParam(required = false) Integer rondasPartida) {

        if (rondasPartida == null) {
            model.addAttribute("historiales", historiaserv.getHistorial());
        } else {
            model.addAttribute("historiales", historiaserv.getFiltroRondas(rondasPartida));
        }

        model.addAttribute("rondasPartida" , rondasPartida);

        return "historial";
    }

}
