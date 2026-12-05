package dev.cezar.javaweb.api.pedido.relatorio;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.LinkedHashMap;
import java.util.Map;

public record PedidoRelatorioRequest(
        @Schema(description = "Filtro pelo identificador UUID do paciente")
        String pacienteId,

        @Schema(description = "Filtro parcial pelo nome do paciente (ignora maiúsculas/minúsculas)")
        String pacienteNome,

        @Schema(description = "Filtro pela data do pedido no formato ISO (yyyy-MM-dd)")
        String dataPedido
) {

    public Map<String, String> toParametros() {
        var parametros = new LinkedHashMap<String, String>();
        if (this.pacienteId != null && !this.pacienteId.isBlank()) {
            parametros.put("pacienteId", this.pacienteId.trim());
        }
        if (this.pacienteNome != null && !this.pacienteNome.isBlank()) {
            parametros.put("pacienteNome", this.pacienteNome.trim());
        }
        if (this.dataPedido != null && !this.dataPedido.isBlank()) {
            parametros.put("dataPedido", this.dataPedido.trim());
        }
        return parametros;
    }

    public Map<String, String> filtrosAplicados() {
        var filtros = new LinkedHashMap<String, String>();
        if (this.pacienteId != null && !this.pacienteId.isBlank()) {
            filtros.put("ID do Paciente", this.pacienteId.trim());
        }
        if (this.pacienteNome != null && !this.pacienteNome.isBlank()) {
            filtros.put("Nome do Paciente", this.pacienteNome.trim());
        }
        if (this.dataPedido != null && !this.dataPedido.isBlank()) {
            filtros.put("Data do Pedido", this.dataPedido.trim());
        }
        return filtros;
    }
}
