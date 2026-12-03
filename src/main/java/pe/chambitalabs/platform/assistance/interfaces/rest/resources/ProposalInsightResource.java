package pe.chambitalabs.platform.assistance.interfaces.rest.resources;

import java.util.List;
import java.util.UUID;

/** Fit score with its breakdown, and the summary written by AI when it is available. */
public record ProposalInsightResource(UUID proposalId, UUID studentId, int fitScore, FitBreakdown breakdown,
                                      String summary, List<String> strengths, List<String> concerns, String status,
                                      boolean aiGenerated) {

    public record FitBreakdown(int skills, int experience, int rating, int price, int deadline) {
    }
}
