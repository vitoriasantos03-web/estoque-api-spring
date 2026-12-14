package br.com.vitoriasantos.estoque.controller;

import br.com.vitoriasantos.estoque.dto.ProdutoRequest;
import br.com.vitoriasantos.estoque.dto.ProdutoResponse;
import br.com.vitoriasantos.estoque.exception.ProdutoNaoEncontradoException;
import br.com.vitoriasantos.estoque.service.ProdutoService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProdutoController.class)
class ProdutoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ProdutoService produtoService;

    @Test
    void deveCriarProdutoERetornar201() throws Exception {
        ProdutoRequest request = new ProdutoRequest(
                "Monitor 24 polegadas",
                "Monitor Full HD",
                new BigDecimal("899.90"),
                4
        );
        ProdutoResponse response = new ProdutoResponse(
                1L,
                request.nome(),
                request.descricao(),
                request.preco(),
                request.quantidadeEstoque()
        );
        when(produtoService.criar(any(ProdutoRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/produtos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/produtos/1"))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nome").value("Monitor 24 polegadas"));
    }

    @Test
    void deveRetornar400QuandoDadosForemInvalidos() throws Exception {
        String jsonInvalido = """
                {
                  "nome": "",
                  "descricao": "Produto sem nome",
                  "preco": 0,
                  "quantidadeEstoque": -1
                }
                """;

        mockMvc.perform(post("/api/produtos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonInvalido))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.campos.nome").value("O nome é obrigatório"))
                .andExpect(jsonPath("$.campos.preco").value("O preço deve ser maior que zero"))
                .andExpect(jsonPath("$.campos.quantidadeEstoque")
                        .value("A quantidade em estoque não pode ser negativa"));

        verifyNoInteractions(produtoService);
    }

    @Test
    void deveRetornar404QuandoProdutoNaoExistir() throws Exception {
        when(produtoService.buscarPorId(99L))
                .thenThrow(new ProdutoNaoEncontradoException(99L));

        mockMvc.perform(get("/api/produtos/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.erro").value("Produto não encontrado"))
                .andExpect(jsonPath("$.mensagem").value("Produto não encontrado: id=99"));
    }
}
