package pe.chambitalabs.platform.assistance.application.internal.eventhandlers;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;
import pe.chambitalabs.platform.assistance.domain.model.commands.AssistantCommands.AnalyzeProposalCommand;
import pe.chambitalabs.platform.assistance.domain.services.AssistantCommandService;
import pe.chambitalabs.platform.projects.domain.model.events.ProposalSubmitted;

/**
 * Starts the analysis of each new proposal (TS29). Asynchronous and outside of a transaction: the
 * call to the model does not delay the student nor hold a database connection.
 */
@Component
public class ProposalSubmittedEventHandler {

    private final AssistantCommandService commandService;

    public ProposalSubmittedEventHandler(AssistantCommandService commandService) {
        this.commandService = commandService;
    }

    @Async
    @TransactionalEventListener
    public void on(ProposalSubmitted event) {
        commandService.handle(new AnalyzeProposalCommand(event.proposalId()));
    }
}
