package pe.chambitalabs.platform.assistance.application.internal.queryservices;

import org.springframework.stereotype.Service;
import pe.chambitalabs.platform.assistance.application.internal.commandservices.AssistantCommandServiceImpl;
import pe.chambitalabs.platform.assistance.application.internal.outboundservices.ExternalProfilesService;
import pe.chambitalabs.platform.assistance.application.internal.outboundservices.ExternalProjectsService;
import pe.chambitalabs.platform.assistance.domain.model.aggregates.ProposalFeedback;
import pe.chambitalabs.platform.assistance.domain.model.aggregates.ProposalInsight;
import pe.chambitalabs.platform.assistance.domain.model.queries.AssistantQueries.GetProposalFeedbackByProposalIdQuery;
import pe.chambitalabs.platform.assistance.domain.model.queries.AssistantQueries.GetProposalInsightsByProjectIdQuery;
import pe.chambitalabs.platform.assistance.domain.services.AssistantQueryService;
import pe.chambitalabs.platform.assistance.infrastructure.persistence.jpa.repositories.ProposalFeedbackRepository;
import pe.chambitalabs.platform.assistance.infrastructure.persistence.jpa.repositories.ProposalInsightRepository;
import pe.chambitalabs.platform.shared.domain.exceptions.ForbiddenException;
import pe.chambitalabs.platform.shared.domain.exceptions.ResourceNotFoundException;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Analyses of the proposals of a project. Proposals that were not analyzed yet (sent before the
 * assistant existed, or still in process) get their rule-based fit score with status PENDING.
 */
@Service
public class AssistantQueryServiceImpl implements AssistantQueryService {

    private final ProposalInsightRepository insightRepository;
    private final ProposalFeedbackRepository feedbackRepository;
    private final ExternalProjectsService projects;
    private final ExternalProfilesService profiles;

    public AssistantQueryServiceImpl(ProposalInsightRepository insightRepository,
                                     ProposalFeedbackRepository feedbackRepository, ExternalProjectsService projects,
                                     ExternalProfilesService profiles) {
        this.insightRepository = insightRepository;
        this.feedbackRepository = feedbackRepository;
        this.projects = projects;
        this.profiles = profiles;
    }

    @Override
    public List<ProposalInsight> handle(GetProposalInsightsByProjectIdQuery query) {
        if (projects.fetchProject(query.projectId()).isEmpty()) {
            throw new ResourceNotFoundException("projects.project.not-found");
        }
        if (!projects.isProjectOwner(query.projectId(), query.requesterId())) {
            throw new ForbiddenException("projects.owner-required");
        }
        var stored = insightRepository.findByProjectId(query.projectId()).stream()
                .collect(Collectors.toMap(ProposalInsight::getProposalId, Function.identity()));
        var insights = projects.fetchProposals(query.projectId()).stream()
                .map(proposal -> stored.getOrDefault(proposal.proposalId(), new ProposalInsight(proposal.proposalId(),
                        proposal.projectId(), proposal.clientId(), proposal.studentId(),
                        AssistantCommandServiceImpl.fitScore(proposal,
                                profiles.fetchStudentSnapshot(proposal.studentId()).orElse(null)))))
                .toList();
        if (!query.sortByFit()) {
            return insights;
        }
        return insights.stream()
                .sorted(Comparator.comparingInt((ProposalInsight insight) -> insight.getFitScore().value()).reversed())
                .toList();
    }

    @Override
    public Optional<ProposalFeedback> handle(GetProposalFeedbackByProposalIdQuery query) {
        var proposal = projects.fetchProposalSnapshot(query.proposalId())
                .orElseThrow(() -> new ResourceNotFoundException("projects.proposal.not-found"));
        if (!proposal.studentId().equals(query.requesterId())) {
            throw new ForbiddenException("assistant.author-required");
        }
        return feedbackRepository.findByProposalId(query.proposalId());
    }
}
