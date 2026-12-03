package pe.chambitalabs.platform.assistance.domain.model.valueobjects;

import java.util.List;

/** Suggestions of the coach for a proposal before it is sent; it is not stored. */
public record ProposalReview(List<String> suggestions, PriceAssessment priceAssessment, boolean coversDeliverables) {
}
