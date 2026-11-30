package com.ifmt.estoque.controller;

import com.ifmt.estoque.service.LoteService;
import com.ifmt.estoque.service.ProdutoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @Autowired
    private ProdutoService produtoService;

    @Autowired
    private LoteService loteService;

    @GetMapping("/")
    public String carregarDashboard(Model model) {
        // Métricas e Alertas para o Dashboard
        model.addAttribute("totalProdutos", produtoService.listarTodos().size());
        model.addAttribute("proximosVencimento", loteService.listarLotesProximosVencimento(30)); // 30 dias
        model.addAttribute("vencidos", loteService.listarLotesVencidos());

        return "index"; // Aponta para src/main/resources/templates/index.html
    }
}