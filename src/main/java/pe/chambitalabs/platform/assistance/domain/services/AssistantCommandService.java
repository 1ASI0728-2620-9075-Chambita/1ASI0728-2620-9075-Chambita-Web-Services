package pe.chambitalabs.platform.assistance.domain.services;

import pe.chambitalabs.platform.assistance.domain.model.commands.AssistantCommands.AnalyzeProposalCommand;
import pe.chambitalabs.platform.assistance.domain.model.commands.AssistantCommands.GenerateProjectDraftCommand;
import pe.chambitalabs.platform.assistance.domain.model.commands.AssistantCommands.GenerateProposalFeedbackCommand;
import pe.chambitalabs.platform.assistance.domain.model.commands.AssistantCommands.RetryPartialInsightsCommand;
import pe.chambitalabs.platform.assistance.domain.model.commands.AssistantCommands.ReviewProposalCommand;
import pe.chambitalabs.platform.assistance.domain.model.valueobjects.ProjectDraft;
import pe.chambitalabs.platform.assistance.domain.model.valueobjects.ProposalReview;

/** Use cases of the assistant. */
public interface AssistantCommandService {

    ProjectDraft handle(GenerateProjectDraftCommand command);

    ProposalReview handle(ReviewProposalCommand command);

    void handle(AnalyzeProposalCommand command);

    void handle(GenerateProposalFeedbackCommand command);

    int handle(RetryPartialInsightsCommand command);
}
