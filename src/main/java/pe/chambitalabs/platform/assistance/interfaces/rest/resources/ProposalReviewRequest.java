package pe.chambitalabs.platform.assistance.interfaces.rest.resources;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.UUID;

/** Proposal that the student is about to send. */
public record ProposalReviewRequest(@NotNull UUID projectId, @NotNull @Positive BigDecimal price,
                                    @Positive int deliveryDays, @Size(max = 1500) String message) {
}
