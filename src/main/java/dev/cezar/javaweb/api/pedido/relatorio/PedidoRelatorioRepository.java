package dev.cezar.javaweb.api.pedido.relatorio;

import dev.cezar.javaweb.api.pedido.PedidoEntity;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PedidoRelatorioRepository extends Repository<PedidoEntity, UUID>, JpaSpecificationExecutor<PedidoEntity> {

    @Override
    @EntityGraph(attributePaths = {"paciente", "exames"})
    List<PedidoEntity> findAll(Specification<PedidoEntity> spec, Sort sort);

    @Query("""
            select distinct p
            from PedidoEntity p
            join fetch p.paciente
            left join fetch p.exames e
            left join fetch e.tipoExame
            where p.id = :id
            """)
    Optional<PedidoEntity> findByIdComDetalhes(@Param("id") UUID id);
}
