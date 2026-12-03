package pe.chambitalabs.platform.assistance.domain.model.commands;

import java.math.BigDecimal;
import java.util.UUID;

/** Intentions of the Assistance context. */
public final class AssistantCommands {

    private AssistantCommands() {
    }

    public record GenerateProjectDraftCommand(UUID clientId, String description) {
    }

    public record ReviewProposalCommand(UUID studentId, UUID projectId, BigDecimal price, int deliveryDays,
                                        String message) {
    }

    public record AnalyzeProposalCommand(UUID proposalId) {
    }

    public record GenerateProposalFeedbackCommand(UUID proposalId) {
    }

    public record RetryPartialInsightsCommand() {
    }
}
