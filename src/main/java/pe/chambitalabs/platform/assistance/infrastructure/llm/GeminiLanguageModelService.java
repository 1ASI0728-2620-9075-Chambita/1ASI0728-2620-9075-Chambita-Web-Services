package pe.chambitalabs.platform.assistance.infrastructure.llm;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import pe.chambitalabs.platform.assistance.application.internal.outboundservices.LanguageModelException;
import pe.chambitalabs.platform.assistance.application.internal.outboundservices.LanguageModelService;
import pe.chambitalabs.platform.assistance.domain.model.valueobjects.InteractionOutcome;

import java.net.http.HttpClient;
import java.time.Duration;

/**
 * LLM Gateway (anti-corruption layer): implements LanguageModelService over the Gemini API of
 * Google AI Studio. Structured output (JSON validated against the schema of each function), 20 s
 * timeout, and the API key read from an encrypted environment variable. Replacing the provider
 * only means writing another implementation of the port.
 */
@Component
public class GeminiLanguageModelService implements LanguageModelService {

    private static final Logger LOGGER = LoggerFactory.getLogger(GeminiLanguageModelService.class);

    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final String apiKey;
    private final String model;

    public GeminiLanguageModelService(ObjectMapper objectMapper,
                                      @Value("${chambita.assistant.gemini.api-key:}") String apiKey,
                                      @Value("${chambita.assistant.gemini.model:gemini-3.5-flash-lite}") String model,
                                      @Value("${chambita.assistant.gemini.base-url:https://generativelanguage.googleapis.com/v1beta}")
                                      String baseUrl,
                                      @Value("${chambita.assistant.timeout-seconds:20}") int timeoutSeconds) {
        this.objectMapper = objectMapper;
        this.apiKey = apiKey;
        this.model = model;
        var httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
        var requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(Duration.ofSeconds(timeoutSeconds));
        this.restClient = RestClient.builder().baseUrl(baseUrl).requestFactory(requestFactory).build();
        if (apiKey.isBlank()) {
            LOGGER.warn("Language model not configured: the assistant answers that it is unavailable.");
        }
    }

    @Override
    public boolean isConfigured() {
        return !apiKey.isBlank();
    }

    @Override
    public String modelName() {
        return model;
    }

    @Override
    public LanguageModelResult generate(String systemPrompt, String userContent, JsonNode responseSchema) {
        var body = objectMapper.createObjectNode();
        body.putObject("systemInstruction").putArray("parts").addObject().put("text", systemPrompt);
        var content = body.putArray("contents").addObject();
        content.put("role", "user");
        content.putArray("parts").addObject().put("text", userContent);
        var config = body.putObject("generationConfig");
        config.put("responseMimeType", "application/json");
        config.set("responseSchema", responseSchema);
        config.put("temperature", 0.4);
        config.put("maxOutputTokens", 1024);
        if (model.startsWith("gemini-2.5-flash")) {
            config.putObject("thinkingConfig").put("thinkingBudget", 0);
        }
        long start = System.nanoTime();
        JsonNode response;
        try {
            response = restClient.post().uri("/models/{model}:generateContent", model)
                    .header("x-goog-api-key", apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(objectMapper.writeValueAsString(body))
                    .retrieve()
                    .body(JsonNode.class);
        } catch (ResourceAccessException timeout) {
            throw new LanguageModelException(InteractionOutcome.TIMEOUT, elapsed(start), "timeout", timeout);
        } catch (RestClientException error) {
            throw new LanguageModelException(InteractionOutcome.PROVIDER_ERROR, elapsed(start), error.getMessage(),
                    error);
        }
        long latency = elapsed(start);
        var text = response == null ? "" : response.path("candidates").path(0).path("content").path("parts").path(0)
                .path("text").asString("");
        JsonNode output;
        try {
            output = objectMapper.readTree(text);
        } catch (JacksonException invalid) {
            throw new LanguageModelException(InteractionOutcome.INVALID_OUTPUT, latency, "output is not JSON", invalid);
        }
        for (var required : responseSchema.path("required")) {
            if (!output.has(required.asString())) {
                throw new LanguageModelException(InteractionOutcome.INVALID_OUTPUT, latency,
                        "missing field " + required.asString(), null);
            }
        }
        var usage = response.path("usageMetadata");
        return new LanguageModelResult(output, usage.path("promptTokenCount").asInt(0),
                usage.path("candidatesTokenCount").asInt(0), latency);
    }

    private static long elapsed(long start) {
        return (System.nanoTime() - start) / 1_000_000;
    }
}
