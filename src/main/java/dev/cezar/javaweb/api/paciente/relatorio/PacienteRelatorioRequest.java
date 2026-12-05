package dev.cezar.javaweb.api.paciente.relatorio;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.LinkedHashMap;
import java.util.Map;

public record PacienteRelatorioRequest(
        @Schema(description = "Filtro parcial pelo nome do paciente (ignora maiúsculas/minúsculas)")
        String nome,

        @Schema(description = "Filtro exato pelo CPF (11 dígitos)")
        String cpf,

        @Schema(description = "Filtro pelo sexo (MASCULINO ou FEMININO)")
        String sexo
) {

    public Map<String, String> toParametros() {
        var parametros = new LinkedHashMap<String, String>();
        if (this.nome != null && !this.nome.isBlank()) {
            parametros.put("nome", this.nome.trim());
        }
        if (this.cpf != null && !this.cpf.isBlank()) {
            parametros.put("cpf", this.cpf.trim());
        }
        if (this.sexo != null && !this.sexo.isBlank()) {
            parametros.put("sexo", this.sexo.trim());
        }
        return parametros;
    }

    public Map<String, String> filtrosAplicados() {
        var filtros = new LinkedHashMap<String, String>();
        if (this.nome != null && !this.nome.isBlank()) {
            filtros.put("Nome", this.nome.trim());
        }
        if (this.cpf != null && !this.cpf.isBlank()) {
            filtros.put("CPF", this.cpf.trim());
        }
        if (this.sexo != null && !this.sexo.isBlank()) {
            filtros.put("Sexo", this.sexo.trim().toUpperCase());
        }
        return filtros;
    }
}
