package pe.chambitalabs.platform.assistance.application.internal.outboundservices;

import tools.jackson.databind.JsonNode;

/**
 * Port towards the language model; the rest of the context does not know the provider (TS31).
 * The output must follow the JSON schema of each function.
 */
public interface LanguageModelService {

    boolean isConfigured();

    String modelName();

    LanguageModelResult generate(String systemPrompt, String userContent, JsonNode responseSchema);

    /** Output of the model and the data logged in AiInteraction (never the text). */
    record LanguageModelResult(JsonNode output, int inputTokens, int outputTokens, long latencyMs) {
    }
}
