package com.ifmt.estoque.service;

import com.ifmt.estoque.model.Lote;
import com.ifmt.estoque.model.MovimentacaoEstoque;
import com.ifmt.estoque.repository.LoteRepository;
import com.ifmt.estoque.repository.MovimentacaoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class MovimentacaoService {

    @Autowired
    private LoteRepository loteRepository;

    @Autowired
    private MovimentacaoRepository movimentacaoRepository;

    public List<MovimentacaoEstoque> listarHistorico() {
        return movimentacaoRepository.findAllByOrderByDataMovimentacaoDesc();
    }

    @Transactional
    public void registrarEntrada(Long loteId, int quantidadeAdicional) {
        // 1. Busca o lote existente no banco
        Lote lote = loteRepository.findById(loteId)
                .orElseThrow(() -> new RuntimeException("Lote não encontrado com o ID: " + loteId));

        // 2. Atualiza a quantidade somando a nova entrada
        lote.setQuantidade(lote.getQuantidade() + quantidadeAdicional);
        loteRepository.save(lote);

        // 3. Registra a movimentação no histórico
        MovimentacaoEstoque mov = new MovimentacaoEstoque();
        mov.setLote(lote);
        mov.setQuantidade(quantidadeAdicional);
        mov.setDataMovimentacao(LocalDateTime.now());
        mov.setTipoMovimentacao("ENTRADA");
        movimentacaoRepository.save(mov);
    }

    @Transactional
    public void registrarSaidaFefo(Long produtoId, int quantidadeSolicitada) {
        List<Lote> lotesDisponiveis = loteRepository.findByProdutoIdAndQuantidadeGreaterThanOrderByDataValidadeAsc(produtoId, 0);

        int quantidadeRestante = quantidadeSolicitada;

        int estoqueTotal = lotesDisponiveis.stream().mapToInt(Lote::getQuantidade).sum();
        if (estoqueTotal < quantidadeSolicitada) {
            throw new RuntimeException("Estoque insuficiente! Quantidade solicitada: " + quantidadeSolicitada + ", Disponível: " + estoqueTotal);
        }

        for (Lote lote : lotesDisponiveis) {
            if (quantidadeRestante <= 0) {
                break; 
            }

            int quantidadeNoLote = lote.getQuantidade();

            if (quantidadeNoLote <= quantidadeRestante) {
                quantidadeRestante -= quantidadeNoLote;
                lote.setQuantidade(0);
                
                salvarMovimentacao(lote, quantidadeNoLote, "SAIDA_FEFO");
            } else {
                lote.setQuantidade(quantidadeNoLote - quantidadeRestante);
                
                salvarMovimentacao(lote, quantidadeRestante, "SAIDA_FEFO");
                
                quantidadeRestante = 0;
            }

            loteRepository.save(lote);
        }
    }

    public void salvarMovimentacao(Lote lote, int quantidadeMovimentada, String tipoMovimentacao) {
        MovimentacaoEstoque mov = new MovimentacaoEstoque();
        mov.setLote(lote);
        mov.setQuantidade(quantidadeMovimentada);
        mov.setDataMovimentacao(LocalDateTime.now());
        mov.setTipoMovimentacao(tipoMovimentacao);
        movimentacaoRepository.save(mov);
    }
}