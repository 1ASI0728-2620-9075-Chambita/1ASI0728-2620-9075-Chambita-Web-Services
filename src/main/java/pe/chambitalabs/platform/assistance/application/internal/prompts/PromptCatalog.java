package pe.chambitalabs.platform.assistance.application.internal.prompts;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import pe.chambitalabs.platform.assistance.domain.model.valueobjects.AssistantFeature;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.EnumMap;
import java.util.Map;

/** Versioned prompt templates, one per function (for example, proposal-insight/v1). */
@Component
public class PromptCatalog {

    private static final Map<AssistantFeature, String> VERSIONS = Map.of(
            AssistantFeature.PROJECT_DRAFT, "project-draft/v1",
            AssistantFeature.PROPOSAL_INSIGHT, "proposal-insight/v1",
            AssistantFeature.PROPOSAL_REVIEW, "proposal-review/v1",
            AssistantFeature.PROPOSAL_FEEDBACK, "proposal-feedback/v1");

    private final Map<AssistantFeature, PromptTemplate> templates = new EnumMap<>(AssistantFeature.class);

    public PromptCatalog(ObjectMapper objectMapper) {
        VERSIONS.forEach((feature, version) -> templates.put(feature, new PromptTemplate(version,
                read("prompts/" + version + ".txt"),
                objectMapper.readTree(read("prompts/" + version + ".schema.json")))));
    }

    public PromptTemplate get(AssistantFeature feature) {
        return templates.get(feature);
    }

    private static String read(String path) {
        try {
            return new ClassPathResource(path).getContentAsString(StandardCharsets.UTF_8);
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }

    /** System prompt and JSON schema of the answer. */
    public record PromptTemplate(String version, String systemPrompt, JsonNode schema) {
    }
}
