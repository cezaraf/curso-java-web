package dev.cezar.javaweb.api.pedido.relatorio;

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
class PedidoRelatorioControllerTest {

    private static final String API_LISTAGEM = "/api/v1/pedido/relatorio";
    private static final String API_DETALHE = "/api/v1/pedido/{id}/relatorio";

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
                        .with(RelatorioTestSupport.jwtComPermissoes(Permissoes.PACIENTE_LER)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Deve gerar relatório PDF de listagem filtrando por pacienteNome e dataPedido")
    void deveGerarRelatorioListagemComFiltros() throws Exception {
        var tipo = salvarTipoExame("9501", "Geral Rel", "Rotina laboratorial");
        var exameA = salvarExame(tipo, "Hemograma Pedido Rel", "Avaliação hematológica");
        var exameB = salvarExame(tipo, "Creatinina Pedido Rel", "Função renal");

        var pacienteA = salvarPaciente("Mariana Oliveira Rel", "33344455566", LocalDate.of(1988, 2, 11), PacienteEntity.Sexo.FEMININO);
        var pacienteB = salvarPaciente("Marcos Pereira Rel", "77788899900", LocalDate.of(1979, 9, 3), PacienteEntity.Sexo.MASCULINO);

        salvarPedido(LocalDate.of(2026, 11, 15), pacienteA, List.of(exameA));
        salvarPedido(LocalDate.of(2026, 11, 18), pacienteB, List.of(exameB));

        var pdfBytes = this.mockMvc.perform(get(API_LISTAGEM)
                        .param("pacienteNome", "mariana")
                        .param("dataPedido", "2026-11-15")
                        .with(RelatorioTestSupport.jwtComPermissoes(Permissoes.PEDIDO_LER)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, containsString("relatorio-pedidos.pdf")))
                .andReturn()
                .getResponse()
                .getContentAsByteArray();

        var texto = RelatorioTestSupport.extrairTextoPdf(pdfBytes);
        assertTrue(texto.contains("Relatório de Pedidos"));
        assertTrue(texto.contains("Mariana Oliveira Rel"));
        assertTrue(texto.contains("15/11/2026"));
        assertTrue(texto.contains("Hemograma Pedido Rel"));
        assertFalse(texto.contains("Marcos Pereira Rel"));
    }

    @Test
    @DisplayName("Deve gerar relatório PDF detalhado com dados do paciente e exames solicitados")
    void deveGerarRelatorioDetalheComPacienteEExames() throws Exception {
        var tipo = salvarTipoExame("9601", "Hepatico Rel", "Perfil hepático");
        var exame1 = salvarExame(tipo, "TGO AST Rel", "Transaminase oxalacética");
        var exame2 = salvarExame(tipo, "TGP ALT Rel", "Transaminase pirúvica");
        var paciente = salvarPaciente("Lucas Mendes Rel", "22233344455", LocalDate.of(1991, 6, 18), PacienteEntity.Sexo.MASCULINO);
        var pedido = salvarPedido(LocalDate.of(2026, 12, 2), paciente, List.of(exame1, exame2));

        var pdfBytes = this.mockMvc.perform(get(API_DETALHE, pedido.getId())
                        .with(RelatorioTestSupport.jwtComPermissoes(Permissoes.PEDIDO_LER)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andReturn()
                .getResponse()
                .getContentAsByteArray();

        var texto = RelatorioTestSupport.extrairTextoPdf(pdfBytes);
        assertTrue(texto.contains("Detalhe do Pedido"));
        assertTrue(texto.contains("02/12/2026"));
        assertTrue(texto.contains("Lucas Mendes Rel"));
        assertTrue(texto.contains("222.333.444-55"));
        assertTrue(texto.contains("TGO AST Rel"));
        assertTrue(texto.contains("TGP ALT Rel"));
        assertTrue(texto.contains("Hepatico Rel"));
    }

    @Test
    @DisplayName("Deve gerar relatório PDF vazio quando pacienteId não for um UUID válido")
    void deveGerarRelatorioVazioQuandoPacienteIdInvalido() throws Exception {
        var pdfBytes = this.mockMvc.perform(get(API_LISTAGEM)
                        .param("pacienteId", "nao-e-um-uuid")
                        .with(RelatorioTestSupport.jwtComPermissoes(Permissoes.PEDIDO_LER)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andReturn()
                .getResponse()
                .getContentAsByteArray();

        var texto = RelatorioTestSupport.extrairTextoPdf(pdfBytes);
        assertTrue(texto.contains("Nenhum pedido encontrado para os filtros informados."));
    }

    @Test
    @DisplayName("Deve retornar 404 ao gerar relatório detalhado de pedido inexistente")
    void deveRetornar404ParaIdInexistente() throws Exception {
        var id = UUID.randomUUID();
        this.mockMvc.perform(get(API_DETALHE, id)
                        .with(RelatorioTestSupport.jwtComPermissoes(Permissoes.PEDIDO_LER)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.statusHttp").value(HttpStatus.NOT_FOUND.value()))
                .andExpect(jsonPath("$.mensagem").value(Mensagens.PEDIDO_NAO_ENCONTRADO.formatted(id)));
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

    private PacienteEntity salvarPaciente(String nome, String cpf, LocalDate nascimento, PacienteEntity.Sexo sexo) {
        var entity = new PacienteEntity();
        entity.setNome(nome);
        entity.setCpf(cpf);
        entity.setDataNascimento(nascimento);
        entity.setSexo(sexo);
        return this.pacienteCreateRepository.save(entity);
    }

    private PedidoEntity salvarPedido(LocalDate dataPedido, PacienteEntity paciente, List<ExameEntity> exames) {
        var entity = new PedidoEntity();
        entity.setDataPedido(dataPedido);
        entity.setPaciente(paciente);
        entity.setExames(exames);
        return this.pedidoCreateRepository.save(entity);
    }
}
