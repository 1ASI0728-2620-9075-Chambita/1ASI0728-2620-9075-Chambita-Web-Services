package pe.chambitalabs.platform.assistance.domain.model.events;

import pe.chambitalabs.platform.shared.domain.model.events.DomainEvent;

import java.time.Instant;
import java.util.UUID;

/** Recommendations are ready for a student whose proposal was not chosen. */
public record ProposalFeedbackGenerated(UUID feedbackId, UUID proposalId, UUID studentId, String projectTitle,
                                        Instant occurredOn) implements DomainEvent {
}
