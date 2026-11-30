package com.ifmt.estoque.controller;

import com.ifmt.estoque.model.Lote;
import com.ifmt.estoque.service.FornecedorService;
import com.ifmt.estoque.service.LoteService;
import com.ifmt.estoque.service.ProdutoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/lotes")
public class LoteController {

    @Autowired
    private LoteService loteService;

    @Autowired
    private ProdutoService produtoService;

    @Autowired
    private FornecedorService fornecedorService;

    @GetMapping
    public String listarLotes(Model model) {
        model.addAttribute("lotes", loteService.listarTodos());
        return "lotes/lista";
    }

    @GetMapping("/novo")
    public String exibirFormularioNovo(Model model) {
        model.addAttribute("lote", new Lote());
        model.addAttribute("produtos", produtoService.listarTodos());
        model.addAttribute("fornecedores", fornecedorService.listarTodos());
        return "lotes/form";
    }

    @PostMapping("/salvar")
    public String salvarLote(@ModelAttribute Lote lote) {
        loteService.salvar(lote);
        return "redirect:/lotes";
    }

    @GetMapping("/editar/{id}")
    public String exibirFormularioEditar(@PathVariable Long id, Model model) {
        model.addAttribute("lote", loteService.buscarPorId(id));
        model.addAttribute("produtos", produtoService.listarTodos());
        model.addAttribute("fornecedores", fornecedorService.listarTodos());
        return "lotes/form";
    }

    @GetMapping("/deletar/{id}")
    public String deletarLote(@PathVariable Long id) {
        loteService.deletar(id);
        return "redirect:/lotes";
    }
}