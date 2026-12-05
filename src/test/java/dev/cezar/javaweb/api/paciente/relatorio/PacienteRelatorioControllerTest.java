package dev.cezar.javaweb.api.paciente.relatorio;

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
class PacienteRelatorioControllerTest {

    private static final String API_LISTAGEM = "/api/v1/paciente/relatorio";
    private static final String API_DETALHE = "/api/v1/paciente/{id}/relatorio";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PacienteCreateRepository pacienteCreateRepository;

    @Autowired
    private TipoExameCreateRepository tipoExameCreateRepository;

    @Autowired
    private ExameCreateRepository exameCreateRepository;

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
                        .with(RelatorioTestSupport.jwtComPermissoes(Permissoes.EXAME_LER)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Deve gerar relatório PDF de listagem filtrando por nome, cpf e sexo")
    void deveGerarRelatorioListagemComFiltros() throws Exception {
        var pacienteA = salvarPaciente("Beatriz Almeida Rel", "98765432100", LocalDate.of(1992, 3, 14), PacienteEntity.Sexo.FEMININO);
        var pacienteB = salvarPaciente("Roberto Souza Rel", "11122233344", LocalDate.of(1980, 7, 10), PacienteEntity.Sexo.MASCULINO);

        var pdfBytes = this.mockMvc.perform(get(API_LISTAGEM)
                        .param("nome", "beatriz")
                        .param("cpf", "98765432100")
                        .param("sexo", "FEMININO")
                        .with(RelatorioTestSupport.jwtComPermissoes(Permissoes.PACIENTE_LER)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, containsString("relatorio-pacientes.pdf")))
                .andReturn()
                .getResponse()
                .getContentAsByteArray();

        var texto = RelatorioTestSupport.extrairTextoPdf(pdfBytes);
        assertTrue(texto.contains("Relatório de Pacientes"));
        assertTrue(texto.contains(pacienteA.getNome()));
        assertTrue(texto.contains("987.654.321-00"));
        assertTrue(texto.contains("14/03/1992"));
        assertTrue(texto.contains("Feminino"));
        assertFalse(texto.contains(pacienteB.getNome()));
    }

    @Test
    @DisplayName("Deve gerar relatório PDF detalhado com histórico de pedidos e exames do paciente")
    void deveGerarRelatorioDetalheComPedidosAssociados() throws Exception {
        var paciente = salvarPaciente("Fernanda Costa Rel", "55566677788", LocalDate.of(1995, 8, 25), PacienteEntity.Sexo.FEMININO);

        var tipo = new TipoExameEntity();
        tipo.setCodigo("9101");
        tipo.setNome("Hormonio Rel");
        tipo.setDescricao("Dosagens hormonais");
        tipo = this.tipoExameCreateRepository.save(tipo);

        var exame = new ExameEntity();
        exame.setNome("TSH Ultra Sensivel Rel");
        exame.setDescricao("Avaliação da tireoide");
        exame.setTipoExame(tipo);
        exame = this.exameCreateRepository.save(exame);

        var pedido = new PedidoEntity();
        pedido.setDataPedido(LocalDate.of(2026, 12, 1));
        pedido.setPaciente(paciente);
        pedido.setExames(List.of(exame));
        this.pedidoCreateRepository.save(pedido);

        var pdfBytes = this.mockMvc.perform(get(API_DETALHE, paciente.getId())
                        .with(RelatorioTestSupport.jwtComPermissoes(Permissoes.PACIENTE_LER)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andReturn()
                .getResponse()
                .getContentAsByteArray();

        var texto = RelatorioTestSupport.extrairTextoPdf(pdfBytes);
        assertTrue(texto.contains("Detalhe do Paciente"));
        assertTrue(texto.contains(paciente.getNome()));
        assertTrue(texto.contains("555.666.777-88"));
        assertTrue(texto.contains("01/12/2026"));
        assertTrue(texto.contains("TSH Ultra Sensivel Rel"));
        assertTrue(texto.contains("Hormonio Rel"));
    }

    @Test
    @DisplayName("Deve retornar 404 ao gerar relatório detalhado de paciente inexistente")
    void deveRetornar404ParaIdInexistente() throws Exception {
        var id = UUID.randomUUID();
        this.mockMvc.perform(get(API_DETALHE, id)
                        .with(RelatorioTestSupport.jwtComPermissoes(Permissoes.PACIENTE_LER)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.statusHttp").value(HttpStatus.NOT_FOUND.value()))
                .andExpect(jsonPath("$.mensagem").value(Mensagens.PACIENTE_NAO_ENCONTRADO.formatted(id)));
    }

    private PacienteEntity salvarPaciente(String nome, String cpf, LocalDate nascimento, PacienteEntity.Sexo sexo) {
        var entity = new PacienteEntity();
        entity.setNome(nome);
        entity.setCpf(cpf);
        entity.setDataNascimento(nascimento);
        entity.setSexo(sexo);
        return this.pacienteCreateRepository.save(entity);
    }
}
