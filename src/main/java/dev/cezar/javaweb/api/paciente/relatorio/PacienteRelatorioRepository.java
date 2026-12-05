package dev.cezar.javaweb.api.paciente.relatorio;

import dev.cezar.javaweb.api.paciente.PacienteEntity;
import dev.cezar.javaweb.api.pedido.PedidoEntity;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PacienteRelatorioRepository extends Repository<PacienteEntity, UUID>, JpaSpecificationExecutor<PacienteEntity> {

    Optional<PacienteEntity> findById(UUID id);

    @Query("""
            select distinct p
            from PedidoEntity p
            left join fetch p.exames e
            left join fetch e.tipoExame
            where p.paciente.id = :pacienteId
            order by p.dataPedido desc
            """)
    List<PedidoEntity> findPedidosByPacienteId(@Param("pacienteId") UUID pacienteId);
}
