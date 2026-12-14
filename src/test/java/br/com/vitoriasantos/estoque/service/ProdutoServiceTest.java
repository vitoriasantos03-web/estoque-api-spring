package br.com.vitoriasantos.estoque.service;

import br.com.vitoriasantos.estoque.dto.ProdutoRequest;
import br.com.vitoriasantos.estoque.dto.ProdutoResponse;
import br.com.vitoriasantos.estoque.exception.ProdutoNaoEncontradoException;
import br.com.vitoriasantos.estoque.model.Produto;
import br.com.vitoriasantos.estoque.repository.ProdutoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProdutoServiceTest {

    @Mock
    private ProdutoRepository produtoRepository;

    @InjectMocks
    private ProdutoService produtoService;

    @Test
    void deveCriarProduto() {
        ProdutoRequest request = new ProdutoRequest(
                "Teclado mecânico",
                "Teclado ABNT2",
                new BigDecimal("249.90"),
                12
        );
        when(produtoRepository.save(any(Produto.class))).thenAnswer(invocation -> {
            Produto produto = invocation.getArgument(0);
            ReflectionTestUtils.setField(produto, "id", 1L);
            return produto;
        });

        ProdutoResponse response = produtoService.criar(request);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.nome()).isEqualTo("Teclado mecânico");
        assertThat(response.preco()).isEqualByComparingTo("249.90");
        assertThat(response.quantidadeEstoque()).isEqualTo(12);
        verify(produtoRepository).save(any(Produto.class));
    }

    @Test
    void deveAtualizarProdutoExistente() {
        Produto produto = new Produto("Mouse", null, new BigDecimal("89.90"), 5);
        ReflectionTestUtils.setField(produto, "id", 2L);
        ProdutoRequest request = new ProdutoRequest(
                "Mouse sem fio",
                "Mouse óptico sem fio",
                new BigDecimal("119.90"),
                8
        );
        when(produtoRepository.findById(2L)).thenReturn(Optional.of(produto));
        when(produtoRepository.save(produto)).thenReturn(produto);

        ProdutoResponse response = produtoService.atualizar(2L, request);

        assertThat(response.nome()).isEqualTo("Mouse sem fio");
        assertThat(response.quantidadeEstoque()).isEqualTo(8);
        verify(produtoRepository).save(produto);
    }

    @Test
    void deveLancarExcecaoAoBuscarProdutoInexistente() {
        when(produtoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> produtoService.buscarPorId(99L))
                .isInstanceOf(ProdutoNaoEncontradoException.class)
                .hasMessage("Produto não encontrado: id=99");
    }
}
