package pe.chambitalabs.platform.assistance.domain.model.valueobjects;

import java.math.BigDecimal;

/** Suggested budget range in soles. */
public record BudgetRange(BigDecimal min, BigDecimal max) {
}
