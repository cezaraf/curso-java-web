package dev.cezar.javaweb.api.paciente.relatorio;

import dev.cezar.javaweb.api.base.RelatorioPdfGenerator;
import dev.cezar.javaweb.api.paciente.PacienteNotFoundException;
import dev.cezar.javaweb.api.paciente.list.PacienteSpecificationBuilder;
import dev.cezar.javaweb.exception.NeovitaExceptionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PacienteRelatorioService {

    private static final String TEMPLATE_LISTAGEM = "relatorios/paciente/listagem";
    private static final String TEMPLATE_DETALHE = "relatorios/paciente/detalhe";

    private final PacienteRelatorioRepository repository;
    private final RelatorioPdfGenerator pdfGenerator;

    @Transactional(readOnly = true)
    public byte[] gerarListagem(PacienteRelatorioRequest request) {
        var filtro = request != null ? request : new PacienteRelatorioRequest(null, null, null);
        var spec = PacienteSpecificationBuilder.build(filtro.toParametros());
        var pacientes = this.repository.findAll(spec, Sort.by(Sort.Direction.ASC, "nome"));

        return this.pdfGenerator.gerar(TEMPLATE_LISTAGEM, Map.of(
                "pacientes", pacientes,
                "filtros", filtro.filtrosAplicados()
        ));
    }

    @Transactional(readOnly = true)
    public byte[] gerarDetalhe(UUID id) throws PacienteNotFoundException {
        NeovitaExceptionUtils.lancarSe(id == null, "O parâmetro id é obrigatório para geração do relatório de paciente!");
        var paciente = this.repository.findById(id)
                .orElseThrow(() -> new PacienteNotFoundException(id));
        var pedidos = this.repository.findPedidosByPacienteId(id);

        return this.pdfGenerator.gerar(TEMPLATE_DETALHE, Map.of(
                "paciente", paciente,
                "pedidos", pedidos
        ));
    }
}
