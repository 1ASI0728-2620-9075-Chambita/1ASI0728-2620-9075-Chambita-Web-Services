package pe.chambitalabs.platform.assistance.domain.model.events;

import pe.chambitalabs.platform.shared.domain.model.events.DomainEvent;

import java.time.Instant;
import java.util.UUID;

/** The analysis of a proposal is ready for the client (COMPLETED or PARTIAL). */
public record ProposalInsightGenerated(UUID insightId, UUID proposalId, UUID projectId, UUID clientId, int fitScore,
                                       String status, Instant occurredOn) implements DomainEvent {
}
