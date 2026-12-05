package dev.cezar.javaweb.api.tipoexame.relatorio;

import dev.cezar.javaweb.api.tipoexame.TipoExameEntity;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface TipoExameRelatorioRepository extends Repository<TipoExameEntity, UUID>, JpaSpecificationExecutor<TipoExameEntity> {

    @Query("""
            select distinct t
            from TipoExameEntity t
            left join fetch t.exames e
            where t.id = :id
            """)
    Optional<TipoExameEntity> findByIdComExames(@Param("id") UUID id);
}
