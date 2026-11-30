package com.ifmt.estoque.controller;

import com.ifmt.estoque.service.LoteService;
import com.ifmt.estoque.service.MovimentacaoService;
import com.ifmt.estoque.service.ProdutoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/movimentacoes")
public class MovimentacaoController {

    @Autowired
    private MovimentacaoService movimentacaoService;

    @Autowired
    private ProdutoService produtoService;

    @Autowired
    private LoteService loteService; // Injete o LoteService para listar os lotes disponíveis

    // --- ENTRADA DE ESTOQUE ---

    @GetMapping("/entrada")
    public String exibirFormularioEntrada(Model model) {
        model.addAttribute("lotes", loteService.listarTodos());
        return "movimentacoes/entrada";
    }

    @PostMapping("/entrada")
    public String registrarEntrada(@RequestParam Long loteId, 
                                   @RequestParam Integer quantidade) {
        movimentacaoService.registrarEntrada(loteId, quantidade);
        return "redirect:/movimentacoes?sucesso=Entrada registrada com sucesso!";
    }

    @GetMapping
    public String listarHistorico(Model model) {
        model.addAttribute("movimentacoes", movimentacaoService.listarHistorico());
        return "movimentacoes/historico";
    }


    @GetMapping("/saida")
    public String exibirFormularioSaida(Model model) {
        model.addAttribute("produtos", produtoService.listarTodos());
        return "movimentacoes/saida";
    }

    @PostMapping("/saida")
    public String registrarSaida(@RequestParam Long produtoId, 
                                 @RequestParam Integer quantidade, 
                                 Model model) {
        try {
            movimentacaoService.registrarSaidaFefo(produtoId, quantidade);
            return "redirect:/?sucesso=Saida registrada com sucesso!";
        } catch (RuntimeException e) {
            model.addAttribute("erro", e.getMessage());
            model.addAttribute("produtos", produtoService.listarTodos());
            return "movimentacoes/saida";
        }
    }
}