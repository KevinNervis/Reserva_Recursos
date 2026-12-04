package com.senai.sa.controllers;

import com.senai.sa.dtos.UsuarioDto;
import com.senai.sa.services.UsuarioService;
import java.security.Principal;
import org.springframework.dao.DataIntegrityViolationException;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/usuarios")
public class UsuarioController {
    private final UsuarioService service;

    public UsuarioController(UsuarioService service) {
        this.service = service;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("itens", service.obter());
        return "usuarios/listagem";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("form", new UsuarioDto());
        return "usuarios/formulario";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("form", service.buscarPorId(id));
        return "usuarios/formulario";
    }

    @PostMapping
    public String cadastrar(@Valid @ModelAttribute("form") UsuarioDto form, BindingResult erros,
                            RedirectAttributes redirect) {
        form.setId(null);
        if (erros.hasErrors()) {
            return "usuarios/formulario";
        }
        try {
            service.cadastrar(form);
        } catch (IllegalArgumentException e) {
            erros.reject("cadastro", e.getMessage());
            return "usuarios/formulario";
        } catch (DataIntegrityViolationException e) {
            erros.reject("duplicado", "E-mail ou matrícula já cadastrados.");
            return "usuarios/formulario";
        }
        redirect.addFlashAttribute("sucesso", "Usuário cadastrado.");
        return "redirect:/usuarios";
    }

    @PutMapping("/{id}")
    public String atualizar(@PathVariable Long id, @Valid @ModelAttribute("form") UsuarioDto form,
                            BindingResult erros, RedirectAttributes redirect) {
        form.setId(id);
        if (erros.hasErrors()) {
            return "usuarios/formulario";
        }
        try {
            service.atualizar(id, form);
        } catch (IllegalArgumentException e) {
            erros.reject("edicao", e.getMessage());
            return "usuarios/formulario";
        } catch (DataIntegrityViolationException e) {
            erros.reject("duplicado", "E-mail ou matrícula já cadastrados.");
            return "usuarios/formulario";
        }
        redirect.addFlashAttribute("sucesso", "Usuário atualizado.");
        return "redirect:/usuarios";
    }

    @DeleteMapping("/{id}")
    public String remover(@PathVariable Long id, Principal sessao, RedirectAttributes redirect) {
        try {
            service.remover(id, Long.valueOf(sessao.getName()));
            redirect.addFlashAttribute("sucesso", "Usuário excluído.");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/usuarios";
    }
}
