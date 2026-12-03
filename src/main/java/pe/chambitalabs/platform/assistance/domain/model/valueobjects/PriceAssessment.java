package pe.chambitalabs.platform.assistance.domain.model.valueobjects;

import java.math.BigDecimal;

/** Price of a proposal compared with the budget of the project. */
public enum PriceAssessment {
    BELOW_RANGE, WITHIN_RANGE, ABOVE_RANGE;

    /** Below 50% of the budget looks unrealistic; above the budget, expensive. */
    public static PriceAssessment of(BigDecimal price, BigDecimal budget) {
        if (price.compareTo(budget) > 0) {
            return ABOVE_RANGE;
        }
        if (price.compareTo(budget.multiply(BigDecimal.valueOf(0.5))) < 0) {
            return BELOW_RANGE;
        }
        return WITHIN_RANGE;
    }
}
