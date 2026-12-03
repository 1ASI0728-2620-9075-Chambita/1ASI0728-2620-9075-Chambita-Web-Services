package pe.chambitalabs.platform.assistance.domain.model.valueobjects;

import java.util.List;

/** Project draft returned to the client; it is not stored and the client edits it before publishing. */
public record ProjectDraft(String title, String description, String category, List<String> deliverables,
                           List<String> skills, BudgetRange budgetRange, Integer suggestedDeliveryDays,
                           List<String> followUpQuestions) {

    /** The description had enough detail to propose a project. */
    public boolean isSufficient() {
        return title != null && !title.isBlank() && description != null && !description.isBlank();
    }
}
