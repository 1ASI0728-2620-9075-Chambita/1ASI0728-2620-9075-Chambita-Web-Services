package pe.chambitalabs.platform.assistance.interfaces.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import pe.chambitalabs.platform.assistance.domain.model.queries.AssistantQueries.GetProposalFeedbackByProposalIdQuery;
import pe.chambitalabs.platform.assistance.domain.services.AssistantQueryService;
import pe.chambitalabs.platform.assistance.interfaces.rest.resources.ProposalFeedbackResource;
import pe.chambitalabs.platform.assistance.interfaces.rest.transform.AssistantResourceAssembler;
import pe.chambitalabs.platform.shared.domain.exceptions.ResourceNotFoundException;
import pe.chambitalabs.platform.shared.infrastructure.security.AuthenticatedUser;

import java.util.UUID;

/** Recommendations of a proposal that was not chosen; only for its author (TS30, US42). */
@RestController
@Tag(name = "Assistant", description = "Chambita IA: suggestions that the user reviews and decides on")
public class ProposalFeedbackController {

    private final AssistantQueryService queryService;

    public ProposalFeedbackController(AssistantQueryService queryService) {
        this.queryService = queryService;
    }

    @GetMapping("/api/v1/assistant/proposals/{proposalId}/feedback")
    @Operation(summary = "Returns the recommendations generated when the proposal was not chosen")
    public ProposalFeedbackResource feedback(@PathVariable UUID proposalId,
                                             @AuthenticationPrincipal AuthenticatedUser principal) {
        return queryService.handle(new GetProposalFeedbackByProposalIdQuery(proposalId, principal.id()))
                .map(AssistantResourceAssembler::toResource)
                .orElseThrow(() -> new ResourceNotFoundException("assistant.feedback.not-found"));
    }
}
