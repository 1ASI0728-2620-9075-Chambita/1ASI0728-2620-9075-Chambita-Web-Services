package pe.chambitalabs.platform.assistance.infrastructure.persistence.jpa.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.chambitalabs.platform.assistance.domain.model.aggregates.ProposalInsight;
import pe.chambitalabs.platform.assistance.domain.model.valueobjects.InsightStatus;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProposalInsightRepository extends JpaRepository<ProposalInsight, UUID> {

    Optional<ProposalInsight> findByProposalId(UUID proposalId);

    List<ProposalInsight> findByProjectId(UUID projectId);

    List<ProposalInsight> findTop20ByStatusAndAttemptsLessThan(InsightStatus status, int attempts);
}
