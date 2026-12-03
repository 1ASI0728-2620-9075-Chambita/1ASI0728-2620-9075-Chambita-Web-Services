package pe.chambitalabs.platform.assistance.domain.model.aggregates;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import pe.chambitalabs.platform.assistance.domain.model.valueobjects.AssistantFeature;
import pe.chambitalabs.platform.assistance.domain.model.valueobjects.InteractionOutcome;
import pe.chambitalabs.platform.shared.domain.model.aggregates.AuditableAbstractAggregateRoot;

import java.util.UUID;

/** Record of each call to the model, without the text that was sent (Ley 29733). */
@Entity
@Table(schema = "assistance", name = "ai_interactions")
public class AiInteraction extends AuditableAbstractAggregateRoot<AiInteraction> {

    @Column(name = "user_id")
    private UUID userId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private AssistantFeature feature;

    @Column(name = "prompt_version", nullable = false, length = 40)
    private String promptVersion;

    @Column(name = "model", length = 60)
    private String model;

    @Column(name = "input_tokens", nullable = false)
    private int inputTokens;

    @Column(name = "output_tokens", nullable = false)
    private int outputTokens;

    @Column(name = "latency_ms", nullable = false)
    private long latencyMs;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private InteractionOutcome outcome;

    protected AiInteraction() {
    }

    public AiInteraction(UUID userId, AssistantFeature feature, String promptVersion, String model, int inputTokens,
                         int outputTokens, long latencyMs, InteractionOutcome outcome) {
        this.userId = userId;
        this.feature = feature;
        this.promptVersion = promptVersion;
        this.model = model;
        this.inputTokens = inputTokens;
        this.outputTokens = outputTokens;
        this.latencyMs = latencyMs;
        this.outcome = outcome;
    }

    public AssistantFeature getFeature() {
        return feature;
    }

    public InteractionOutcome getOutcome() {
        return outcome;
    }
}
