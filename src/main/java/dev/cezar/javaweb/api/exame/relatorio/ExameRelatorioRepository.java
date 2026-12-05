package dev.cezar.javaweb.api.exame.relatorio;

import dev.cezar.javaweb.api.exame.ExameEntity;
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

public interface ExameRelatorioRepository extends Repository<ExameEntity, UUID>, JpaSpecificationExecutor<ExameEntity> {

    @Override
    @EntityGraph(attributePaths = "tipoExame")
    List<ExameEntity> findAll(Specification<ExameEntity> spec, Sort sort);

    @Query("""
            select e
            from ExameEntity e
            join fetch e.tipoExame
            where e.id = :id
            """)
    Optional<ExameEntity> findByIdComTipoExame(@Param("id") UUID id);

    @Query("""
            select distinct p
            from PedidoEntity p
            join fetch p.paciente
            join p.exames e
            where e.id = :exameId
            order by p.dataPedido desc
            """)
    List<PedidoEntity> findPedidosByExameId(@Param("exameId") UUID exameId);
}
