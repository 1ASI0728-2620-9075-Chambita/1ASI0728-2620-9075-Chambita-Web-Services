package pe.chambitalabs.platform.assistance.interfaces.rest.resources;

import java.math.BigDecimal;
import java.util.List;

/** Draft suggested by AI; the client reviews and edits it before publishing (aiGenerated = true). */
public record ProjectDraftResource(boolean sufficient, String title, String description, String category,
                                   List<String> deliverables, List<String> skills, BigDecimal budgetMin,
                                   BigDecimal budgetMax, Integer suggestedDeliveryDays,
                                   List<String> followUpQuestions, boolean aiGenerated) {
}
