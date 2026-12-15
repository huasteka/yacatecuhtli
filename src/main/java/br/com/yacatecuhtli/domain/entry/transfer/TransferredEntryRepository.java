package br.com.yacatecuhtli.domain.entry.transfer;

import br.com.yacatecuhtli.core.entity.EntityRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TransferredEntryRepository extends EntityRepository<TransferredEntry> {

    boolean existsBySourceIdOrTargetId(Integer sourceId, Integer targetId);

}
