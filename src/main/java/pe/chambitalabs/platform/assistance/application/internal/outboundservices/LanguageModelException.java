package pe.chambitalabs.platform.assistance.application.internal.outboundservices;

import pe.chambitalabs.platform.assistance.domain.model.valueobjects.InteractionOutcome;

/** The model did not give a valid answer in time. */
public class LanguageModelException extends RuntimeException {

    private final InteractionOutcome outcome;
    private final long latencyMs;

    public LanguageModelException(InteractionOutcome outcome, long latencyMs, String message, Throwable cause) {
        super(message, cause);
        this.outcome = outcome;
        this.latencyMs = latencyMs;
    }

    public InteractionOutcome outcome() {
        return outcome;
    }

    public long latencyMs() {
        return latencyMs;
    }
}
