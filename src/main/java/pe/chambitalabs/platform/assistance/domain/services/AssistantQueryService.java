package pe.chambitalabs.platform.assistance.domain.services;

import pe.chambitalabs.platform.assistance.domain.model.aggregates.ProposalFeedback;
import pe.chambitalabs.platform.assistance.domain.model.aggregates.ProposalInsight;
import pe.chambitalabs.platform.assistance.domain.model.queries.AssistantQueries.GetProposalFeedbackByProposalIdQuery;
import pe.chambitalabs.platform.assistance.domain.model.queries.AssistantQueries.GetProposalInsightsByProjectIdQuery;

import java.util.List;
import java.util.Optional;

/** Queries of the analyses and recommendations. */
public interface AssistantQueryService {

    List<ProposalInsight> handle(GetProposalInsightsByProjectIdQuery query);

    Optional<ProposalFeedback> handle(GetProposalFeedbackByProposalIdQuery query);
}
