package pe.chambitalabs.platform.assistance.infrastructure.persistence.jpa.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.chambitalabs.platform.assistance.domain.model.aggregates.ProposalFeedback;

import java.util.Optional;
import java.util.UUID;

public interface ProposalFeedbackRepository extends JpaRepository<ProposalFeedback, UUID> {

    Optional<ProposalFeedback> findByProposalId(UUID proposalId);

    boolean existsByProposalId(UUID proposalId);
}
