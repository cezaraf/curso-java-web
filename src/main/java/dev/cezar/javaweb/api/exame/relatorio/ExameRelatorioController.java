package dev.cezar.javaweb.api.exame.relatorio;

import dev.cezar.javaweb.api.base.RelatorioPdfGenerator;
import dev.cezar.javaweb.api.exame.ExameNotFoundException;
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
@RequestMapping("/api/v1/exame")
@PreAuthorize(Permissoes.PODE_LER_EXAME)
@Tag(name = "Exame", description = "Gestão de Exames")
public class ExameRelatorioController {

    private final ExameRelatorioService service;

    @GetMapping("/relatorio")
    @Operation(summary = "Gera relatório PDF de listagem de exames com os filtros de nome, tipoExame e tipoExameId")
    @ApiResponse(responseCode = "200", description = "Relatório PDF gerado com sucesso",
            content = @Content(mediaType = MediaType.APPLICATION_PDF_VALUE))
    public ResponseEntity<byte[]> relatorioListagem(@ParameterObject ExameRelatorioRequest request) {
        var pdf = this.service.gerarListagem(request);
        return RelatorioPdfGenerator.pdfResponse(pdf, "relatorio-exames.pdf");
    }

    @GetMapping("/{id}/relatorio")
    @Operation(summary = "Gera relatório PDF detalhado de um exame, seu tipo de exame e pedidos associados")
    @ApiResponse(responseCode = "200", description = "Relatório PDF detalhado gerado com sucesso",
            content = @Content(mediaType = MediaType.APPLICATION_PDF_VALUE))
    public ResponseEntity<byte[]> relatorioDetalhe(@PathVariable("id") UUID id) throws ExameNotFoundException {
        var pdf = this.service.gerarDetalhe(id);
        return RelatorioPdfGenerator.pdfResponse(pdf, "relatorio-exame-" + id + ".pdf");
    }
}
