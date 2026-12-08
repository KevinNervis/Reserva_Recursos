package com.senai.sa.controllers;

import com.senai.sa.dtos.RecursoDto;
import com.senai.sa.services.RecursoService;
import com.senai.sa.enums.TipoRecurso;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/recursos")
public class RecursoController {
    private final RecursoService service;

    public RecursoController(RecursoService service) {
        this.service = service;
    }

    @ModelAttribute("tipos")
    public TipoRecurso[] tipos() {
        return TipoRecurso.values();
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("itens", service.obterEmOrdemAlfabetica());
        return "recursos/listagem";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("form", new RecursoDto());
        return "recursos/formulario";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("form", service.buscarPorId(id));
        return "recursos/formulario";
    }

    @PostMapping
    public String cadastrar(@Valid @ModelAttribute("form") RecursoDto form, BindingResult erros,
                            RedirectAttributes redirect) {
        form.setId(null);
        if (erros.hasErrors()) {
            return "recursos/formulario";
        }
        service.cadastrar(form);
        redirect.addFlashAttribute("sucesso", "Recurso cadastrado.");
        return "redirect:/recursos";
    }

    @PutMapping("/{id}")
    public String atualizar(@PathVariable Long id, @Valid @ModelAttribute("form") RecursoDto form,
                            BindingResult erros, RedirectAttributes redirect) {
        form.setId(id);
        if (erros.hasErrors()) {
            return "recursos/formulario";
        }
        service.atualizar(id, form);
        redirect.addFlashAttribute("sucesso", "Recurso atualizado.");
        return "redirect:/recursos";
    }

    @DeleteMapping("/{id}")
    public String remover(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            service.remover(id);
            redirect.addFlashAttribute("sucesso", "Recurso excluído.");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/recursos";
    }
}
