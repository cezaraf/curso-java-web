package dev.cezar.javaweb.api.exame.relatorio;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.LinkedHashMap;
import java.util.Map;

public record ExameRelatorioRequest(
        @Schema(description = "Filtro parcial pelo nome do exame (ignora maiúsculas/minúsculas)")
        String nome,

        @Schema(description = "Filtro parcial pelo nome do tipo de exame")
        String tipoExame,

        @Schema(description = "Filtro pelo identificador UUID do tipo de exame")
        String tipoExameId
) {

    public Map<String, String> toParametros() {
        var parametros = new LinkedHashMap<String, String>();
        if (this.nome != null && !this.nome.isBlank()) {
            parametros.put("nome", this.nome.trim());
        }
        if (this.tipoExame != null && !this.tipoExame.isBlank()) {
            parametros.put("tipoExame", this.tipoExame.trim());
        }
        if (this.tipoExameId != null && !this.tipoExameId.isBlank()) {
            parametros.put("tipoExameId", this.tipoExameId.trim());
        }
        return parametros;
    }

    public Map<String, String> filtrosAplicados() {
        var filtros = new LinkedHashMap<String, String>();
        if (this.nome != null && !this.nome.isBlank()) {
            filtros.put("Nome", this.nome.trim());
        }
        if (this.tipoExame != null && !this.tipoExame.isBlank()) {
            filtros.put("Tipo de Exame", this.tipoExame.trim());
        }
        if (this.tipoExameId != null && !this.tipoExameId.isBlank()) {
            filtros.put("ID Tipo de Exame", this.tipoExameId.trim());
        }
        return filtros;
    }
}
