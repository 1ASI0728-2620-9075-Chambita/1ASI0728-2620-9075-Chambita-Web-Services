package pe.chambitalabs.platform.assistance.domain.model.valueobjects;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collection;

/** Data of the proposal, the project and the student used to calculate the fit score. */
public record FitInputs(Collection<String> requiredSkills, String projectCategory, Collection<String> studentSkills,
                        Collection<String> studentCategories, int issuedCertificates, BigDecimal averageRating,
                        int ratingCount, BigDecimal price, BigDecimal budget, LocalDate deliveryDate,
                        LocalDate deadline) {
}
