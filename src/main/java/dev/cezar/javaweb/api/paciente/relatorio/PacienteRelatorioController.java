package dev.cezar.javaweb.api.paciente.relatorio;

import dev.cezar.javaweb.api.base.RelatorioPdfGenerator;
import dev.cezar.javaweb.api.paciente.PacienteNotFoundException;
import dev.cezar.javaweb.config.Permissoes;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/paciente")
@PreAuthorize(Permissoes.PODE_LER_PACIENTE)
@Tag(name = "Paciente", description = "Gestão de Pacientes")
public class PacienteRelatorioController {

    private final PacienteRelatorioService service;

    @GetMapping("/relatorio")
    @Operation(summary = "Gera relatório PDF de listagem de pacientes com os filtros de nome, cpf e sexo")
    @ApiResponse(responseCode = "200", description = "Relatório PDF gerado com sucesso",
            content = @Content(mediaType = MediaType.APPLICATION_PDF_VALUE))
    public ResponseEntity<byte[]> relatorioListagem(@ParameterObject PacienteRelatorioRequest request) {
        var pdf = this.service.gerarListagem(request);
        return RelatorioPdfGenerator.pdfResponse(pdf, "relatorio-pacientes.pdf");
    }

    @GetMapping("/{id}/relatorio")
    @Operation(summary = "Gera relatório PDF detalhado de um paciente e seu histórico de pedidos")
    @ApiResponse(responseCode = "200", description = "Relatório PDF detalhado gerado com sucesso",
            content = @Content(mediaType = MediaType.APPLICATION_PDF_VALUE))
    public ResponseEntity<byte[]> relatorioDetalhe(@PathVariable("id") UUID id) throws PacienteNotFoundException {
        var pdf = this.service.gerarDetalhe(id);
        return RelatorioPdfGenerator.pdfResponse(pdf, "relatorio-paciente-" + id + ".pdf");
    }
}
