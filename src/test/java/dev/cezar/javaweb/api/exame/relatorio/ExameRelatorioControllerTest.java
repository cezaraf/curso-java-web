package dev.cezar.javaweb.api.exame.relatorio;

import dev.cezar.javaweb.advice.Mensagens;
import dev.cezar.javaweb.api.RelatorioTestSupport;
import dev.cezar.javaweb.api.exame.ExameEntity;
import dev.cezar.javaweb.api.exame.create.ExameCreateRepository;
import dev.cezar.javaweb.api.paciente.PacienteEntity;
import dev.cezar.javaweb.api.paciente.create.PacienteCreateRepository;
import dev.cezar.javaweb.api.pedido.PedidoEntity;
import dev.cezar.javaweb.api.pedido.create.PedidoCreateRepository;
import dev.cezar.javaweb.api.tipoexame.TipoExameEntity;
import dev.cezar.javaweb.api.tipoexame.create.TipoExameCreateRepository;
import dev.cezar.javaweb.config.Permissoes;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("teste")
class ExameRelatorioControllerTest {

    private static final String API_LISTAGEM = "/api/v1/exame/relatorio";
    private static final String API_DETALHE = "/api/v1/exame/{id}/relatorio";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TipoExameCreateRepository tipoExameCreateRepository;

    @Autowired
    private ExameCreateRepository exameCreateRepository;

    @Autowired
    private PacienteCreateRepository pacienteCreateRepository;

    @Autowired
    private PedidoCreateRepository pedidoCreateRepository;

    @Test
    @DisplayName("Deve retornar 401 sem autenticação")
    void deveRetornar401SemAutenticacao() throws Exception {
        this.mockMvc.perform(get(API_LISTAGEM))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Deve retornar 403 sem permissão de leitura")
    void deveRetornar403SemPermissao() throws Exception {
        this.mockMvc.perform(get(API_LISTAGEM)
                        .with(RelatorioTestSupport.jwtComPermissoes(Permissoes.TIPO_EXAME_LER)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Deve gerar relatório PDF de listagem filtrando por tipoExameId e nome")
    void deveGerarRelatorioListagemComFiltros() throws Exception {
        var tipoA = salvarTipoExame("8101", "Imuno Rel", "Imunologia");
        var tipoB = salvarTipoExame("8102", "Micro Rel", "Microbiologia");
        var exameA = salvarExame(tipoA, "Sorologia Dengue Rel", "Detecção de anticorpos");
        var exameB = salvarExame(tipoB, "Urocultura Rel", "Cultura bacteriana");

        var pdfBytes = this.mockMvc.perform(get(API_LISTAGEM)
                        .param("nome", "sorologia")
                        .param("tipoExameId", tipoA.getId().toString())
                        .with(RelatorioTestSupport.jwtComPermissoes(Permissoes.EXAME_LER)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, containsString("relatorio-exames.pdf")))
                .andReturn()
                .getResponse()
                .getContentAsByteArray();

        var texto = RelatorioTestSupport.extrairTextoPdf(pdfBytes);
        assertTrue(texto.contains("Relatório de Exames"));
        assertTrue(texto.contains(exameA.getNome()));
        assertTrue(texto.contains(tipoA.getNome()));
        assertFalse(texto.contains(exameB.getNome()));
    }

    @Test
    @DisplayName("Deve gerar relatório PDF detalhado com tipo de exame e pedidos associados")
    void deveGerarRelatorioDetalheComDadosAssociados() throws Exception {
        var tipo = salvarTipoExame("8201", "Cardio Rel", "Marcadores cardíacos");
        var exame = salvarExame(tipo, "Troponina I Rel", "Marcador de lesão miocárdica");

        var paciente = new PacienteEntity();
        paciente.setNome("Carlos Eduardo Rel");
        paciente.setCpf("12345678901");
        paciente.setDataNascimento(LocalDate.of(1985, 5, 20));
        paciente.setSexo(PacienteEntity.Sexo.MASCULINO);
        paciente = this.pacienteCreateRepository.save(paciente);

        var pedido = new PedidoEntity();
        pedido.setDataPedido(LocalDate.of(2026, 11, 20));
        pedido.setPaciente(paciente);
        pedido.setExames(List.of(exame));
        this.pedidoCreateRepository.save(pedido);

        var pdfBytes = this.mockMvc.perform(get(API_DETALHE, exame.getId())
                        .with(RelatorioTestSupport.jwtComPermissoes(Permissoes.EXAME_LER)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andReturn()
                .getResponse()
                .getContentAsByteArray();

        var texto = RelatorioTestSupport.extrairTextoPdf(pdfBytes);
        assertTrue(texto.contains("Detalhe do Exame"));
        assertTrue(texto.contains(exame.getNome()));
        assertTrue(texto.contains(tipo.getCodigo()));
        assertTrue(texto.contains(tipo.getNome()));
        assertTrue(texto.contains("Carlos Eduardo Rel"));
        assertTrue(texto.contains("123.456.789-01"));
        assertTrue(texto.contains("20/11/2026"));
    }

    @Test
    @DisplayName("Deve retornar 404 ao gerar relatório detalhado de exame inexistente")
    void deveRetornar404ParaIdInexistente() throws Exception {
        var id = UUID.randomUUID();
        this.mockMvc.perform(get(API_DETALHE, id)
                        .with(RelatorioTestSupport.jwtComPermissoes(Permissoes.EXAME_LER)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.statusHttp").value(HttpStatus.NOT_FOUND.value()))
                .andExpect(jsonPath("$.mensagem").value(Mensagens.EXAME_NAO_ENCONTRADO.formatted(id)));
    }

    private TipoExameEntity salvarTipoExame(String codigo, String nome, String descricao) {
        var entity = new TipoExameEntity();
        entity.setCodigo(codigo);
        entity.setNome(nome);
        entity.setDescricao(descricao);
        return this.tipoExameCreateRepository.save(entity);
    }

    private ExameEntity salvarExame(TipoExameEntity tipo, String nome, String descricao) {
        var entity = new ExameEntity();
        entity.setNome(nome);
        entity.setDescricao(descricao);
        entity.setTipoExame(tipo);
        return this.exameCreateRepository.save(entity);
    }
}
