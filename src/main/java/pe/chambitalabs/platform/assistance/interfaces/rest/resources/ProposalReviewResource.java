package pe.chambitalabs.platform.assistance.interfaces.rest.resources;

import java.util.List;

/** Suggestions of the coach; the student decides whether to apply them. */
public record ProposalReviewResource(List<String> suggestions, String priceAssessment, boolean coversDeliverables,
                                     boolean aiGenerated) {
}
