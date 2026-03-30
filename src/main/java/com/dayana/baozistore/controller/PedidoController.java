package com.dayana.baozistore.controller;

import com.dayana.baozistore.model.Cliente;
import com.dayana.baozistore.model.Pedido;
import com.dayana.baozistore.model.Produto;
import com.dayana.baozistore.repository.ClienteRepository;
import com.dayana.baozistore.repository.PedidoRepository;
import com.dayana.baozistore.repository.ProdutoRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/pedidos")
public class PedidoController {

    private final PedidoRepository pedidoRepository;
    private final ClienteRepository clienteRepository;
    private final ProdutoRepository produtoRepository;

    public PedidoController(PedidoRepository pedidoRepository,
                            ClienteRepository clienteRepository,
                            ProdutoRepository produtoRepository) {
        this.pedidoRepository = pedidoRepository;
        this.clienteRepository = clienteRepository;
        this.produtoRepository = produtoRepository;
    }

    @PostMapping
    public ResponseEntity<?> criar(@RequestBody Pedido pedido) {
        if (pedido.getCliente() == null || pedido.getCliente().getId() == null) {
            return ResponseEntity.badRequest().body("Cliente é obrigatório.");
        }

        if (pedido.getProduto() == null || pedido.getProduto().getId() == null) {
            return ResponseEntity.badRequest().body("Produto é obrigatório.");
        }

        Cliente cliente = clienteRepository.findById(pedido.getCliente().getId()).orElse(null);
        Produto produto = produtoRepository.findById(pedido.getProduto().getId()).orElse(null);

        if (cliente == null) {
            return ResponseEntity.badRequest().body("Cliente não encontrado.");
        }

        if (produto == null) {
            return ResponseEntity.badRequest().body("Produto não encontrado.");
        }

        pedido.setCliente(cliente);
        pedido.setProduto(produto);

        Pedido salvo = pedidoRepository.save(pedido);
        return ResponseEntity.ok(salvo);
    }

    @GetMapping
    public List<Pedido> listarTodos() {
        return pedidoRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Pedido> buscarPorId(@PathVariable Long id) {
        return pedidoRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        if (!pedidoRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        pedidoRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> atualizar(@PathVariable Long id, @RequestBody Pedido pedidoAtualizado) {
        return pedidoRepository.findById(id)
                .map(pedido -> {
                    if (pedidoAtualizado.getCliente() == null || pedidoAtualizado.getCliente().getId() == null) {
                        return ResponseEntity.badRequest().body("Cliente é obrigatório.");
                    }

                    if (pedidoAtualizado.getProduto() == null || pedidoAtualizado.getProduto().getId() == null) {
                        return ResponseEntity.badRequest().body("Produto é obrigatório.");
                    }

                    Cliente cliente = clienteRepository.findById(pedidoAtualizado.getCliente().getId()).orElse(null);
                    Produto produto = produtoRepository.findById(pedidoAtualizado.getProduto().getId()).orElse(null);

                    if (cliente == null) {
                        return ResponseEntity.badRequest().body("Cliente não encontrado.");
                    }

                    if (produto == null) {
                        return ResponseEntity.badRequest().body("Produto não encontrado.");
                    }

                    pedido.setCliente(cliente);
                    pedido.setProduto(produto);
                    pedido.setQuantidade(pedidoAtualizado.getQuantidade());

                    Pedido salvo = pedidoRepository.save(pedido);
                    return ResponseEntity.ok(salvo);
                })
                .orElse(ResponseEntity.notFound().build());
    }
}