package br.com.vitoriasantos.estoque.service;

import br.com.vitoriasantos.estoque.dto.ProdutoRequest;
import br.com.vitoriasantos.estoque.dto.ProdutoResponse;
import br.com.vitoriasantos.estoque.exception.ProdutoNaoEncontradoException;
import br.com.vitoriasantos.estoque.model.Produto;
import br.com.vitoriasantos.estoque.repository.ProdutoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProdutoService {

    private final ProdutoRepository produtoRepository;

    public ProdutoService(ProdutoRepository produtoRepository) {
        this.produtoRepository = produtoRepository;
    }

    @Transactional
    public ProdutoResponse criar(ProdutoRequest request) {
        Produto produto = new Produto(
                request.nome().trim(),
                normalizarDescricao(request.descricao()),
                request.preco(),
                request.quantidadeEstoque()
        );
        return ProdutoResponse.de(produtoRepository.save(produto));
    }

    @Transactional(readOnly = true)
    public List<ProdutoResponse> listar() {
        return produtoRepository.findAll().stream()
                .map(ProdutoResponse::de)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProdutoResponse buscarPorId(Long id) {
        return ProdutoResponse.de(buscarEntidade(id));
    }

    @Transactional
    public ProdutoResponse atualizar(Long id, ProdutoRequest request) {
        Produto produto = buscarEntidade(id);
        produto.atualizar(
                request.nome().trim(),
                normalizarDescricao(request.descricao()),
                request.preco(),
                request.quantidadeEstoque()
        );
        return ProdutoResponse.de(produtoRepository.save(produto));
    }

    @Transactional
    public void excluir(Long id) {
        Produto produto = buscarEntidade(id);
        produtoRepository.delete(produto);
    }

    private Produto buscarEntidade(Long id) {
        return produtoRepository.findById(id)
                .orElseThrow(() -> new ProdutoNaoEncontradoException(id));
    }

    private String normalizarDescricao(String descricao) {
        if (descricao == null || descricao.isBlank()) {
            return null;
        }
        return descricao.trim();
    }
}
