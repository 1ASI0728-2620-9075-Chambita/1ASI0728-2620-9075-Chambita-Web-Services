package pe.chambitalabs.platform.assistance.interfaces.rest.transform;

import pe.chambitalabs.platform.assistance.domain.model.aggregates.ProposalFeedback;
import pe.chambitalabs.platform.assistance.domain.model.aggregates.ProposalInsight;
import pe.chambitalabs.platform.assistance.domain.model.valueobjects.InsightStatus;
import pe.chambitalabs.platform.assistance.domain.model.valueobjects.ProjectDraft;
import pe.chambitalabs.platform.assistance.domain.model.valueobjects.ProposalReview;
import pe.chambitalabs.platform.assistance.interfaces.rest.resources.ProjectDraftResource;
import pe.chambitalabs.platform.assistance.interfaces.rest.resources.ProposalFeedbackResource;
import pe.chambitalabs.platform.assistance.interfaces.rest.resources.ProposalInsightResource;
import pe.chambitalabs.platform.assistance.interfaces.rest.resources.ProposalInsightResource.FitBreakdown;
import pe.chambitalabs.platform.assistance.interfaces.rest.resources.ProposalReviewResource;

/** Builds the resources of Assistance; generated texts are marked as suggested by AI. */
public final class AssistantResourceAssembler {

    private AssistantResourceAssembler() {
    }

    public static ProjectDraftResource toResource(ProjectDraft draft) {
        var range = draft.budgetRange();
        return new ProjectDraftResource(draft.isSufficient(), draft.title(), draft.description(), draft.category(),
                draft.deliverables(), draft.skills(), range == null ? null : range.min(),
                range == null ? null : range.max(), draft.suggestedDeliveryDays(), draft.followUpQuestions(), true);
    }

    public static ProposalReviewResource toResource(ProposalReview review) {
        return new ProposalReviewResource(review.suggestions(), review.priceAssessment().name(),
                review.coversDeliverables(), true);
    }

    public static ProposalInsightResource toResource(ProposalInsight insight) {
        var fit = insight.getFitScore();
        return new ProposalInsightResource(insight.getProposalId(), insight.getStudentId(), fit.value(),
                new FitBreakdown(fit.skills(), fit.experience(), fit.rating(), fit.price(), fit.deadline()),
                insight.getSummary(), insight.getStrengths(), insight.getConcerns(), insight.getStatus().name(),
                insight.getStatus() == InsightStatus.COMPLETED);
    }

    public static ProposalFeedbackResource toResource(ProposalFeedback feedback) {
        return new ProposalFeedbackResource(feedback.getProposalId(), feedback.getProjectTitle(),
                feedback.getRecommendations(), feedback.getCreatedAt(), true);
    }
}
