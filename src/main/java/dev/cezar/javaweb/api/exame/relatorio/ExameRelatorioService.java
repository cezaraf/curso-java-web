package dev.cezar.javaweb.api.exame.relatorio;

import dev.cezar.javaweb.api.base.RelatorioPdfGenerator;
import dev.cezar.javaweb.api.base.SpecificationHelper;
import dev.cezar.javaweb.api.exame.ExameEntity;
import dev.cezar.javaweb.api.exame.ExameNotFoundException;
import dev.cezar.javaweb.api.exame.list.ExameSpecificationBuilder;
import dev.cezar.javaweb.exception.NeovitaExceptionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ExameRelatorioService {

    private static final String TEMPLATE_LISTAGEM = "relatorios/exame/listagem";
    private static final String TEMPLATE_DETALHE = "relatorios/exame/detalhe";

    private final ExameRelatorioRepository repository;
    private final RelatorioPdfGenerator pdfGenerator;

    @Transactional(readOnly = true)
    public byte[] gerarListagem(ExameRelatorioRequest request) {
        var filtro = request != null ? request : new ExameRelatorioRequest(null, null, null);
        var parametros = filtro.toParametros();

        List<ExameEntity> exames;
        if (parametros.containsKey("tipoExameId") && !SpecificationHelper.isValidUUID(parametros.get("tipoExameId"))) {
            exames = List.of();
        } else {
            var spec = ExameSpecificationBuilder.build(parametros);
            exames = this.repository.findAll(spec, Sort.by(Sort.Direction.ASC, "nome"));
        }

        return this.pdfGenerator.gerar(TEMPLATE_LISTAGEM, Map.of(
                "exames", exames,
                "filtros", filtro.filtrosAplicados()
        ));
    }

    @Transactional(readOnly = true)
    public byte[] gerarDetalhe(UUID id) throws ExameNotFoundException {
        NeovitaExceptionUtils.lancarSe(id == null, "O parâmetro id é obrigatório para geração do relatório de exame!");
        var exame = this.repository.findByIdComTipoExame(id)
                .orElseThrow(() -> new ExameNotFoundException(id));
        var pedidos = this.repository.findPedidosByExameId(id);

        return this.pdfGenerator.gerar(TEMPLATE_DETALHE, Map.of(
                "exame", exame,
                "pedidos", pedidos
        ));
    }
}
