package dev.cezar.javaweb.api.tipoexame.relatorio;

import dev.cezar.javaweb.advice.Mensagens;
import dev.cezar.javaweb.api.RelatorioTestSupport;
import dev.cezar.javaweb.api.exame.ExameEntity;
import dev.cezar.javaweb.api.exame.create.ExameCreateRepository;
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

import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("teste")
class TipoExameRelatorioControllerTest {

    private static final String API_LISTAGEM = "/api/v1/tipo-exame/relatorio";
    private static final String API_DETALHE = "/api/v1/tipo-exame/{id}/relatorio";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TipoExameCreateRepository tipoExameCreateRepository;

    @Autowired
    private ExameCreateRepository exameCreateRepository;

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
                        .with(RelatorioTestSupport.jwtComPermissoes(Permissoes.PACIENTE_LER)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Deve gerar relatório PDF de listagem aplicando filtros de nome e código")
    void deveGerarRelatorioListagemComFiltros() throws Exception {
        var tipoA = salvarTipoExame("7101", "Hematologia Rel", "Exames de sangue & plaquetas");
        var tipoB = salvarTipoExame("7102", "Urina Relatorio", "Exames de urina");

        var pdfBytes = this.mockMvc.perform(get(API_LISTAGEM)
                        .param("nome", "hematologia rel")
                        .param("codigo", "7101")
                        .with(RelatorioTestSupport.jwtComPermissoes(Permissoes.TIPO_EXAME_LER)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, containsString("relatorio-tipos-exame.pdf")))
                .andReturn()
                .getResponse()
                .getContentAsByteArray();

        var texto = RelatorioTestSupport.extrairTextoPdf(pdfBytes);
        assertTrue(texto.contains("Relatório de Tipos de Exame"));
        assertTrue(texto.contains(tipoA.getCodigo()));
        assertTrue(texto.contains(tipoA.getNome()));
        assertTrue(texto.contains("Exames de sangue & plaquetas"));
        assertFalse(texto.contains(tipoB.getNome()));
    }

    @Test
    @DisplayName("Deve gerar relatório PDF detalhado com exames associados")
    void deveGerarRelatorioDetalheComExamesAssociados() throws Exception {
        var tipo = salvarTipoExame("7201", "Bioquimica Rel", "Análises bioquímicas");
        salvarExame(tipo, "Glicemia em Jejum Rel", "Dosagem de glicose no soro");
        salvarExame(tipo, "Colesterol Total Rel", "Perfil lipídico básico");

        var pdfBytes = this.mockMvc.perform(get(API_DETALHE, tipo.getId())
                        .with(RelatorioTestSupport.jwtComPermissoes(Permissoes.TIPO_EXAME_LER)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andReturn()
                .getResponse()
                .getContentAsByteArray();

        var texto = RelatorioTestSupport.extrairTextoPdf(pdfBytes);
        assertTrue(texto.contains("Detalhe do Tipo de Exame"));
        assertTrue(texto.contains(tipo.getCodigo()));
        assertTrue(texto.contains(tipo.getNome()));
        assertTrue(texto.contains("Glicemia em Jejum Rel"));
        assertTrue(texto.contains("Colesterol Total Rel"));
    }

    @Test
    @DisplayName("Deve gerar relatório PDF vazio quando filtro não encontrar registros")
    void deveGerarRelatorioListagemVazioQuandoFiltroNaoEncontrar() throws Exception {
        var pdfBytes = this.mockMvc.perform(get(API_LISTAGEM)
                        .param("nome", "inexistente-xyz-999")
                        .with(RelatorioTestSupport.jwtComPermissoes(Permissoes.TIPO_EXAME_LER)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andReturn()
                .getResponse()
                .getContentAsByteArray();

        var texto = RelatorioTestSupport.extrairTextoPdf(pdfBytes);
        assertTrue(texto.contains("Nenhum tipo de exame encontrado para os filtros informados."));
    }

    @Test
    @DisplayName("Deve retornar 404 ao gerar relatório detalhado de tipo de exame inexistente")
    void deveRetornar404ParaIdInexistente() throws Exception {
        var id = UUID.randomUUID();
        this.mockMvc.perform(get(API_DETALHE, id)
                        .with(RelatorioTestSupport.jwtComPermissoes(Permissoes.TIPO_EXAME_LER)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.statusHttp").value(HttpStatus.NOT_FOUND.value()))
                .andExpect(jsonPath("$.mensagem").value(Mensagens.TIPO_DE_EXAME_DE_CODIGO_OU_ID_NAO_ENCONTRADO.formatted(id)));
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
