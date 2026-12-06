package com.verdesaudesaude.api.service;

import com.verdesaudesaude.api.entity.ItemPedido;
import com.verdesaudesaude.api.entity.Pedido;
import com.verdesaudesaude.api.entity.Produto;
import com.verdesaudesaude.api.repository.PedidoRepository;
import com.verdesaudesaude.api.repository.ProdutoRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final ProdutoRepository produtoRepository;

    public PedidoService(
            PedidoRepository pedidoRepository,
            ProdutoRepository produtoRepository) {
        this.pedidoRepository = pedidoRepository;
        this.produtoRepository = produtoRepository;
    }

    public List<Pedido> listarTodos() {
        return pedidoRepository.findAll();
    }

    public Pedido buscarPorId(Long id) {
        return pedidoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pedido nao encontrado"));
    }

    @Transactional
    public Pedido salvar(Pedido pedido) {
        if (pedido.getItens() != null) {
            for (ItemPedido item : pedido.getItens()) {
                if (item.getProduto() == null || item.getProduto().getId() == null) {
                    throw new RuntimeException("Produto do item nao informado");
                }

                Produto produto = produtoRepository.findById(item.getProduto().getId())
                        .orElseThrow(() -> new RuntimeException("Produto nao encontrado"));

                item.setProduto(produto);
                item.setPedido(pedido);
                item.setPrecoUnitario(produto.getPreco());
            }
        }

        return pedidoRepository.save(pedido);
    }

    public Pedido atualizar(Long id, Pedido pedido) {
        Pedido pedidoExistente = buscarPorId(id);
        pedidoExistente.setStatus(pedido.getStatus());
        pedidoExistente.setCliente(pedido.getCliente());
        return pedidoRepository.save(pedidoExistente);
    }

    public void excluir(Long id) {
        Pedido pedido = buscarPorId(id);
        pedidoRepository.delete(pedido);
    }
}
