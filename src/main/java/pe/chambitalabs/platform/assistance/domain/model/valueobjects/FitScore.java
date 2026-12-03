package pe.chambitalabs.platform.assistance.domain.model.valueobjects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Fit score from 0 to 100 and its breakdown. It is calculated with rules, without the language model,
 * so the order of the proposals is reproducible and explainable (section 5.9).
 */
@Embeddable
public record FitScore(@Column(name = "fit_score") int value,
                       @Column(name = "fit_skills") int skills,
                       @Column(name = "fit_experience") int experience,
                       @Column(name = "fit_rating") int rating,
                       @Column(name = "fit_price") int price,
                       @Column(name = "fit_deadline") int deadline) {

    public static final int SKILLS_WEIGHT = 35;
    public static final int EXPERIENCE_WEIGHT = 20;
    public static final int RATING_WEIGHT = 20;
    public static final int PRICE_WEIGHT = 15;
    public static final int DEADLINE_WEIGHT = 10;
    private static final int MAX_CERTIFICATES = 3;
    private static final BigDecimal NEUTRAL_RATING = BigDecimal.valueOf(3);

    public static FitScore calculate(FitInputs inputs) {
        int skills = skills(inputs);
        int experience = Math.round(EXPERIENCE_WEIGHT * Math.min(inputs.issuedCertificates(), MAX_CERTIFICATES)
                / (float) MAX_CERTIFICATES);
        var average = inputs.ratingCount() == 0 || inputs.averageRating() == null
                ? NEUTRAL_RATING : inputs.averageRating();
        int rating = average.multiply(BigDecimal.valueOf(RATING_WEIGHT))
                .divide(BigDecimal.valueOf(5), 0, RoundingMode.HALF_UP).intValue();
        int price = price(inputs.price(), inputs.budget());
        int deadline = inputs.deliveryDate().isAfter(inputs.deadline()) ? 0 : DEADLINE_WEIGHT;
        return new FitScore(skills + experience + rating + price + deadline, skills, experience, rating, price,
                deadline);
    }

    /** Share of the required skills the student declares; without required skills, the category. */
    private static int skills(FitInputs inputs) {
        var required = normalize(inputs.requiredSkills());
        if (required.isEmpty()) {
            return inputs.studentCategories().contains(inputs.projectCategory()) ? SKILLS_WEIGHT : 0;
        }
        var declared = normalize(inputs.studentSkills());
        long matched = required.stream()
                .filter(skill -> declared.stream().anyMatch(own -> own.contains(skill) || skill.contains(own)))
                .count();
        return Math.round(SKILLS_WEIGHT * matched / (float) required.size());
    }

    /** Full score within the budget; it goes down in proportion to how much the price exceeds it. */
    private static int price(BigDecimal price, BigDecimal budget) {
        if (price.compareTo(budget) <= 0) {
            return PRICE_WEIGHT;
        }
        var excess = price.subtract(budget).divide(budget, 4, RoundingMode.HALF_UP).doubleValue();
        return (int) Math.max(0, Math.round(PRICE_WEIGHT * (1 - excess)));
    }

    private static Set<String> normalize(java.util.Collection<String> values) {
        return values == null ? Set.of() : values.stream().filter(value -> value != null && !value.isBlank())
                .map(value -> value.trim().toLowerCase(Locale.ROOT)).collect(Collectors.toSet());
    }
}
