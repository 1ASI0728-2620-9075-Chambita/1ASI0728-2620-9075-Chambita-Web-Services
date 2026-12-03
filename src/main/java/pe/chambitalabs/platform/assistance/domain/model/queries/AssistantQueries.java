package pe.chambitalabs.platform.assistance.domain.model.queries;

import java.util.UUID;

/** Queries of the Assistance context. */
public final class AssistantQueries {

    private AssistantQueries() {
    }

    /** sortByFit: order by fit score instead of arrival. */
    public record GetProposalInsightsByProjectIdQuery(UUID projectId, UUID requesterId, boolean sortByFit) {
    }

    public record GetProposalFeedbackByProposalIdQuery(UUID proposalId, UUID requesterId) {
    }
}
