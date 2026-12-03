package pe.chambitalabs.platform.assistance.application.internal.eventhandlers;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;
import pe.chambitalabs.platform.assistance.domain.model.commands.AssistantCommands.GenerateProposalFeedbackCommand;
import pe.chambitalabs.platform.assistance.domain.services.AssistantCommandService;
import pe.chambitalabs.platform.projects.domain.model.events.ProposalDeclined;

/** Generates recommendations for the student whose proposal was not chosen (US42). */
@Component
public class ProposalDeclinedEventHandler {

    private final AssistantCommandService commandService;

    public ProposalDeclinedEventHandler(AssistantCommandService commandService) {
        this.commandService = commandService;
    }

    @Async
    @TransactionalEventListener
    public void on(ProposalDeclined event) {
        commandService.handle(new GenerateProposalFeedbackCommand(event.proposalId()));
    }
}
