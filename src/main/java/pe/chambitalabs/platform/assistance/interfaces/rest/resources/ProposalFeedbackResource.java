package pe.chambitalabs.platform.assistance.interfaces.rest.resources;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Recommendations for a proposal that was not chosen. */
public record ProposalFeedbackResource(UUID proposalId, String projectTitle, List<String> recommendations,
                                       Instant createdAt, boolean aiGenerated) {
}
