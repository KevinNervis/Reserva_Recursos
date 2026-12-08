package com.senai.sa.controllers;

import com.senai.sa.dtos.ReservaDto;
import com.senai.sa.entities.ReservaEntity;
import com.senai.sa.services.RecursoService;
import com.senai.sa.services.ReservaService;
import com.senai.sa.services.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Controller
public class ReservaController {
    private final ReservaService service;
    private final UsuarioService usuarios;
    private final RecursoService recursos;

    public ReservaController(ReservaService service, UsuarioService usuarios, RecursoService recursos) {
        this.service = service;
        this.usuarios = usuarios;
        this.recursos = recursos;
    }

    @GetMapping("/reservas")
    public String listar(Model model) {
        model.addAttribute("reservas", service.obter());
        return "reservas/listagem";
    }

    @GetMapping("/reservas/nova")
    public String nova(Model model) {
        model.addAttribute("form", new ReservaDto());
        return formulario(model);
    }

    @PostMapping("/reservas")
    public String cadastrar(@Valid @ModelAttribute("form") ReservaDto form, BindingResult erros,
                            Model model, RedirectAttributes redirect) {
        if (erros.hasErrors()) {
            return formulario(model);
        }
        try {
            Long id = service.cadastrar(form);
            redirect.addFlashAttribute("sucesso", "Reserva registrada.");
            return "redirect:/reservas/" + id;
        } catch (IllegalArgumentException e) {
            erros.reject("reserva", e.getMessage());
            return formulario(model);
        }
    }

    @GetMapping("/reservas/{id}")
    public String visualizar(@PathVariable Long id, Model model) {
        ReservaEntity reserva = service.buscarPorId(id);
        model.addAttribute("reserva", reserva);
        model.addAttribute("podeCancelar", service.podeCancelar(reserva, LocalDateTime.now()));
        return "reservas/visualizar";
    }

    @GetMapping("/reservas/cancelar/{id}")
    public String confirmar(@PathVariable Long id, Model model) {
        ReservaEntity reserva = service.buscarPorId(id);
        if (!service.podeCancelar(reserva, LocalDateTime.now())) {
            return "redirect:/reservas/" + id;
        }
        model.addAttribute("reserva", reserva);
        return "reservas/cancelar";
    }

    @PutMapping("/reservas/cancelar/{id}")
    public String cancelar(@PathVariable Long id, @RequestParam(defaultValue = "") String observacao,
                           RedirectAttributes redirect) {
        try {
            service.cancelar(id, observacao);
            redirect.addFlashAttribute("sucesso", "Reserva cancelada.");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/reservas/" + id;
    }

    @GetMapping("/agenda")
    public String agenda(@RequestParam(required = false) Long recursoId,
                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data,
                         Model model) {
        model.addAttribute("selecaoRecursos", recursos.obterParaSelecao());
        model.addAttribute("recursoId", recursoId);
        model.addAttribute("data", data);
        if (recursoId != null && data != null) {
            try {
                model.addAttribute("agenda", service.consultarAgenda(recursoId, data));
            } catch (IllegalArgumentException e) {
                model.addAttribute("erro", e.getMessage());
            }
        } else if (recursoId != null || data != null) {
            model.addAttribute("erro", "Selecione um recurso e uma data.");
        }
        return "agenda";
    }

    private String formulario(Model model) {
        model.addAttribute("usuarios", usuarios.obter());
        model.addAttribute("selecaoRecursos", recursos.obterParaSelecao());
        return "reservas/formulario";
    }
}
