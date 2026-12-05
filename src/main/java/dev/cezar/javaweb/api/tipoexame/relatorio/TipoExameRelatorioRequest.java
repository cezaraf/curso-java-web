package dev.cezar.javaweb.api.tipoexame.relatorio;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.LinkedHashMap;
import java.util.Map;

public record TipoExameRelatorioRequest(
        @Schema(description = "Filtro parcial pelo nome do tipo de exame (ignora maiúsculas/minúsculas)")
        String nome,

        @Schema(description = "Filtro parcial pelo código do tipo de exame")
        String codigo
) {

    public Map<String, String> toParametros() {
        var parametros = new LinkedHashMap<String, String>();
        if (this.nome != null && !this.nome.isBlank()) {
            parametros.put("nome", this.nome.trim());
        }
        if (this.codigo != null && !this.codigo.isBlank()) {
            parametros.put("codigo", this.codigo.trim());
        }
        return parametros;
    }

    public Map<String, String> filtrosAplicados() {
        var filtros = new LinkedHashMap<String, String>();
        if (this.nome != null && !this.nome.isBlank()) {
            filtros.put("Nome", this.nome.trim());
        }
        if (this.codigo != null && !this.codigo.isBlank()) {
            filtros.put("Código", this.codigo.trim());
        }
        return filtros;
    }
}
