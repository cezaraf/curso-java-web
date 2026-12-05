package dev.cezar.javaweb.api.pedido.relatorio;

import dev.cezar.javaweb.api.base.RelatorioPdfGenerator;
import dev.cezar.javaweb.api.base.SpecificationHelper;
import dev.cezar.javaweb.api.exame.ExameEntity;
import dev.cezar.javaweb.api.pedido.PedidoEntity;
import dev.cezar.javaweb.api.pedido.PedidoNotFoundException;
import dev.cezar.javaweb.api.pedido.list.PedidoSpecificationBuilder;
import dev.cezar.javaweb.exception.NeovitaExceptionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PedidoRelatorioService {

    private static final String TEMPLATE_LISTAGEM = "relatorios/pedido/listagem";
    private static final String TEMPLATE_DETALHE = "relatorios/pedido/detalhe";

    private final PedidoRelatorioRepository repository;
    private final RelatorioPdfGenerator pdfGenerator;

    @Transactional(readOnly = true)
    public byte[] gerarListagem(PedidoRelatorioRequest request) {
        var filtro = request != null ? request : new PedidoRelatorioRequest(null, null, null);
        var parametros = filtro.toParametros();

        List<PedidoEntity> pedidos;
        if (parametros.containsKey("pacienteId") && !SpecificationHelper.isValidUUID(parametros.get("pacienteId"))) {
            pedidos = List.of();
        } else {
            var spec = PedidoSpecificationBuilder.build(parametros);
            pedidos = this.repository.findAll(spec, Sort.by(Sort.Direction.DESC, "dataPedido"));
        }

        return this.pdfGenerator.gerar(TEMPLATE_LISTAGEM, Map.of(
                "pedidos", pedidos,
                "filtros", filtro.filtrosAplicados()
        ));
    }

    @Transactional(readOnly = true)
    public byte[] gerarDetalhe(UUID id) throws PedidoNotFoundException {
        NeovitaExceptionUtils.lancarSe(id == null, "O parâmetro id é obrigatório para geração do relatório de pedido!");
        var pedido = this.repository.findByIdComDetalhes(id)
                .orElseThrow(() -> new PedidoNotFoundException(id));

        List<ExameEntity> exames = pedido.getExames() == null
                ? List.of()
                : pedido.getExames().stream()
                        .sorted(Comparator.comparing(ExameEntity::getNome, String.CASE_INSENSITIVE_ORDER))
                        .toList();

        return this.pdfGenerator.gerar(TEMPLATE_DETALHE, Map.of(
                "pedido", pedido,
                "exames", exames
        ));
    }
}
