package pe.chambitalabs.platform.assistance.interfaces.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.chambitalabs.platform.assistance.domain.model.commands.AssistantCommands.GenerateProjectDraftCommand;
import pe.chambitalabs.platform.assistance.domain.model.commands.AssistantCommands.ReviewProposalCommand;
import pe.chambitalabs.platform.assistance.domain.services.AssistantCommandService;
import pe.chambitalabs.platform.assistance.interfaces.rest.resources.ProjectDraftRequest;
import pe.chambitalabs.platform.assistance.interfaces.rest.resources.ProjectDraftResource;
import pe.chambitalabs.platform.assistance.interfaces.rest.resources.ProposalReviewRequest;
import pe.chambitalabs.platform.assistance.interfaces.rest.resources.ProposalReviewResource;
import pe.chambitalabs.platform.assistance.interfaces.rest.transform.AssistantResourceAssembler;
import pe.chambitalabs.platform.shared.domain.exceptions.ForbiddenException;
import pe.chambitalabs.platform.shared.infrastructure.security.AuthenticatedUser;

/** Project draft for the client and proposal review for the student (TS28, TS30, US39, US41). */
@RestController
@RequestMapping("/api/v1/assistant")
@Tag(name = "Assistant", description = "Chambita IA: suggestions that the user reviews and decides on")
public class AssistantController {

    private final AssistantCommandService commandService;

    public AssistantController(AssistantCommandService commandService) {
        this.commandService = commandService;
    }

    @PostMapping("/project-drafts")
    @Operation(summary = "Turns a free description of a need into a project draft (it is not published)")
    public ProjectDraftResource draft(@Valid @RequestBody ProjectDraftRequest request,
                                      @AuthenticationPrincipal AuthenticatedUser principal) {
        if (!principal.isClient()) {
            throw new ForbiddenException("projects.client-required");
        }
        return AssistantResourceAssembler.toResource(
                commandService.handle(new GenerateProjectDraftCommand(principal.id(), request.description())));
    }

    @PostMapping("/proposal-reviews")
    @Operation(summary = "Reviews a proposal before it is sent and returns suggestions (it is not sent)")
    public ProposalReviewResource review(@Valid @RequestBody ProposalReviewRequest request,
                                         @AuthenticationPrincipal AuthenticatedUser principal) {
        if (!principal.isStudent()) {
            throw new ForbiddenException("projects.student-required");
        }
        return AssistantResourceAssembler.toResource(commandService.handle(new ReviewProposalCommand(principal.id(),
                request.projectId(), request.price(), request.deliveryDays(), request.message())));
    }
}
