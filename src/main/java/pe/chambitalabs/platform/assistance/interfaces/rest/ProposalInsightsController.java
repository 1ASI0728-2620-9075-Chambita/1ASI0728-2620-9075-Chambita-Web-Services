package pe.chambitalabs.platform.assistance.interfaces.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pe.chambitalabs.platform.assistance.domain.model.queries.AssistantQueries.GetProposalInsightsByProjectIdQuery;
import pe.chambitalabs.platform.assistance.domain.services.AssistantQueryService;
import pe.chambitalabs.platform.assistance.interfaces.rest.resources.ProposalInsightResource;
import pe.chambitalabs.platform.assistance.interfaces.rest.transform.AssistantResourceAssembler;
import pe.chambitalabs.platform.shared.infrastructure.security.AuthenticatedUser;

import java.util.List;
import java.util.UUID;

/** Analysis of the proposals of a project; only for the client who owns it (TS29, US40, US20). */
@RestController
@Tag(name = "Assistant", description = "Chambita IA: suggestions that the user reviews and decides on")
public class ProposalInsightsController {

    private final AssistantQueryService queryService;

    public ProposalInsightsController(AssistantQueryService queryService) {
        this.queryService = queryService;
    }

    @GetMapping("/api/v1/assistant/projects/{projectId}/proposal-insights")
    @Operation(summary = "Lists the fit score, summary and reasons of each proposal; sort=fit orders by fit")
    public List<ProposalInsightResource> insights(@PathVariable UUID projectId,
                                                  @RequestParam(defaultValue = "arrival") String sort,
                                                  @AuthenticationPrincipal AuthenticatedUser principal) {
        return queryService.handle(new GetProposalInsightsByProjectIdQuery(projectId, principal.id(),
                        "fit".equalsIgnoreCase(sort))).stream()
                .map(AssistantResourceAssembler::toResource).toList();
    }
}
