package pe.chambitalabs.platform.assistance.domain;

import org.junit.jupiter.api.Test;
import pe.chambitalabs.platform.assistance.domain.model.valueobjects.FitInputs;
import pe.chambitalabs.platform.assistance.domain.model.valueobjects.FitScore;
import pe.chambitalabs.platform.assistance.domain.model.valueobjects.PriceAssessment;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class FitScoreTest {

    private static final LocalDate DEADLINE = LocalDate.of(2026, 12, 20);

    private static FitInputs inputs(List<String> required, List<String> skills, int certificates, String average,
                                    int ratings, int price, LocalDate delivery) {
        return new FitInputs(required, "GRAPHIC_DESIGN", skills, List.of("GRAPHIC_DESIGN"), certificates,
                average == null ? null : new BigDecimal(average), ratings, BigDecimal.valueOf(price),
                BigDecimal.valueOf(250), delivery, DEADLINE);
    }

    @Test
    void perfectProposalScores100() {
        var score = FitScore.calculate(inputs(List.of("Canva", "Photoshop"), List.of("canva", "Adobe Photoshop"), 3,
                "5.0", 4, 230, DEADLINE));
        assertThat(score.value()).isEqualTo(100);
        assertThat(score.skills()).isEqualTo(35);
    }

    @Test
    void newStudentGetsNeutralRatingAndNoExperience() {
        var score = FitScore.calculate(inputs(List.of("Canva"), List.of("Canva"), 0, null, 0, 200, DEADLINE));
        assertThat(score.rating()).isEqualTo(12);
        assertThat(score.experience()).isZero();
        assertThat(score.value()).isEqualTo(35 + 0 + 12 + 15 + 10);
    }

    @Test
    void partialSkillsPriceAboveBudgetAndLateDelivery() {
        var score = FitScore.calculate(inputs(List.of("Canva", "Photoshop"), List.of("Canva"), 1, "4.0", 2, 300,
                DEADLINE.plusDays(1)));
        assertThat(score.skills()).isEqualTo(18);
        assertThat(score.experience()).isEqualTo(7);
        assertThat(score.rating()).isEqualTo(16);
        assertThat(score.price()).isEqualTo(12);
        assertThat(score.deadline()).isZero();
    }

    @Test
    void withoutRequiredSkillsTheCategoryCounts() {
        var score = FitScore.calculate(inputs(List.of(), List.of(), 0, null, 0, 250, DEADLINE));
        assertThat(score.skills()).isEqualTo(35);
    }

    @Test
    void priceAssessmentAgainstBudget() {
        var budget = BigDecimal.valueOf(250);
        assertThat(PriceAssessment.of(BigDecimal.valueOf(100), budget)).isEqualTo(PriceAssessment.BELOW_RANGE);
        assertThat(PriceAssessment.of(BigDecimal.valueOf(240), budget)).isEqualTo(PriceAssessment.WITHIN_RANGE);
        assertThat(PriceAssessment.of(BigDecimal.valueOf(260), budget)).isEqualTo(PriceAssessment.ABOVE_RANGE);
    }
}
