package dev.cezar.javaweb.api.tipoexame.relatorio;

import dev.cezar.javaweb.api.base.RelatorioPdfGenerator;
import dev.cezar.javaweb.api.exame.ExameEntity;
import dev.cezar.javaweb.api.tipoexame.TipoExameEntity;
import dev.cezar.javaweb.api.tipoexame.TipoExameNotFoundException;
import dev.cezar.javaweb.api.tipoexame.list.TipoExameSpecificationBuilder;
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
public class TipoExameRelatorioService {

    private static final String TEMPLATE_LISTAGEM = "relatorios/tipo-exame/listagem";
    private static final String TEMPLATE_DETALHE = "relatorios/tipo-exame/detalhe";

    private final TipoExameRelatorioRepository repository;
    private final RelatorioPdfGenerator pdfGenerator;

    @Transactional(readOnly = true)
    public byte[] gerarListagem(TipoExameRelatorioRequest request) {
        var filtro = request != null ? request : new TipoExameRelatorioRequest(null, null);
        var spec = TipoExameSpecificationBuilder.build(filtro.toParametros());
        var tiposExame = this.repository.findAll(spec, Sort.by(Sort.Direction.ASC, "nome"));

        return this.pdfGenerator.gerar(TEMPLATE_LISTAGEM, Map.of(
                "tiposExame", tiposExame,
                "filtros", filtro.filtrosAplicados()
        ));
    }

    @Transactional(readOnly = true)
    public byte[] gerarDetalhe(UUID id) throws TipoExameNotFoundException {
        NeovitaExceptionUtils.lancarSe(id == null, "O parâmetro id é obrigatório para geração do relatório de tipo de exame!");
        TipoExameEntity tipoExame = this.repository.findByIdComExames(id)
                .orElseThrow(() -> new TipoExameNotFoundException(id.toString()));

        List<ExameEntity> exames = tipoExame.getExames() == null
                ? List.of()
                : tipoExame.getExames().stream()
                        .sorted(Comparator.comparing(ExameEntity::getNome, String.CASE_INSENSITIVE_ORDER))
                        .toList();

        return this.pdfGenerator.gerar(TEMPLATE_DETALHE, Map.of(
                "tipoExame", tipoExame,
                "exames", exames
        ));
    }
}
