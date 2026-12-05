package dev.cezar.javaweb.api.tipoexame.relatorio;

import dev.cezar.javaweb.api.base.RelatorioPdfGenerator;
import dev.cezar.javaweb.api.tipoexame.TipoExameNotFoundException;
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
@RequestMapping("/api/v1/tipo-exame")
@PreAuthorize(Permissoes.PODE_LER_TIPO_EXAME)
@Tag(name = "Tipo de Exame", description = "Gestão de Tipos de Exame")
public class TipoExameRelatorioController {

    private final TipoExameRelatorioService service;

    @GetMapping("/relatorio")
    @Operation(summary = "Gera relatório PDF de listagem de tipos de exame com os filtros de nome e codigo")
    @ApiResponse(responseCode = "200", description = "Relatório PDF gerado com sucesso",
            content = @Content(mediaType = MediaType.APPLICATION_PDF_VALUE))
    public ResponseEntity<byte[]> relatorioListagem(@ParameterObject TipoExameRelatorioRequest request) {
        var pdf = this.service.gerarListagem(request);
        return RelatorioPdfGenerator.pdfResponse(pdf, "relatorio-tipos-exame.pdf");
    }

    @GetMapping("/{id}/relatorio")
    @Operation(summary = "Gera relatório PDF detalhado de um tipo de exame e seus exames associados")
    @ApiResponse(responseCode = "200", description = "Relatório PDF detalhado gerado com sucesso",
            content = @Content(mediaType = MediaType.APPLICATION_PDF_VALUE))
    public ResponseEntity<byte[]> relatorioDetalhe(@PathVariable("id") UUID id) throws TipoExameNotFoundException {
        var pdf = this.service.gerarDetalhe(id);
        return RelatorioPdfGenerator.pdfResponse(pdf, "relatorio-tipo-exame-" + id + ".pdf");
    }
}
