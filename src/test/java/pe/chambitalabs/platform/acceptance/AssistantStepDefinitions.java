package pe.chambitalabs.platform.acceptance;

import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import org.mockito.Mockito;
import pe.chambitalabs.platform.assistance.application.internal.outboundservices.LanguageModelException;
import pe.chambitalabs.platform.assistance.application.internal.outboundservices.LanguageModelService;
import pe.chambitalabs.platform.assistance.application.internal.outboundservices.LanguageModelService.LanguageModelResult;
import pe.chambitalabs.platform.assistance.domain.model.valueobjects.InteractionOutcome;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;
import java.util.List;
import java.util.stream.StreamSupport;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

/** Simulates the language model: it answers according to the schema each function asks for. */
public class AssistantStepDefinitions {

    private final ScenarioContext context;
    private final LanguageModelService languageModel;
    private final ObjectMapper objectMapper;

    public AssistantStepDefinitions(ScenarioContext context, LanguageModelService languageModel,
                                    ObjectMapper objectMapper) {
        this.context = context;
        this.languageModel = languageModel;
        this.objectMapper = objectMapper;
    }

    @Before
    public void simulateTheModel() {
        Mockito.reset(languageModel);
        when(languageModel.isConfigured()).thenReturn(true);
        when(languageModel.modelName()).thenReturn("simulated-model");
        when(languageModel.generate(anyString(), anyString(), any(JsonNode.class))).thenAnswer(invocation -> {
            JsonNode schema = invocation.getArgument(2);
            var required = StreamSupport.stream(schema.path("required").spliterator(), false)
                    .map(JsonNode::asString).toList();
            String json;
            if (required.contains("title")) {
                json = """
                        {"title":"Catálogo digital para tienda de ropa","description":"Catálogo en PDF con 12 productos.",
                         "category":"GRAPHIC_DESIGN","deliverables":["Catálogo PDF","Imágenes editadas"],
                         "skills":["Canva","Photoshop"],"budgetMin":200,"budgetMax":350,"suggestedDeliveryDays":7,
                         "followUpQuestions":["¿Cuántos productos tendrá el catálogo?"]}
                        """;
            } else if (required.contains("summary")) {
                json = """
                        {"summary":"Propone tres bocetos dentro del presupuesto.","strengths":["Domina Illustrator"],
                         "concerns":[]}
                        """;
            } else if (required.contains("suggestions")) {
                json = """
                        {"suggestions":["Menciona los entregables del proyecto."],"coversDeliverables":false}
                        """;
            } else {
                json = """
                        {"recommendations":["Muestra ejemplos de trabajos parecidos en tu portafolio."]}
                        """;
            }
            return new LanguageModelResult(objectMapper.readTree(json), 120, 80, 350);
        });
    }

    @Given("the language model does not answer")
    public void theLanguageModelDoesNotAnswer() {
        when(languageModel.generate(anyString(), anyString(), any(JsonNode.class)))
                .thenThrow(new LanguageModelException(InteractionOutcome.TIMEOUT, 20000, "timeout", null));
    }

    @Then("the proposal insights of the project are {string}")
    public void theProposalInsightsAre(String status) {
        var token = context.actor(context.get("client")).token();
        await().atMost(Duration.ofSeconds(10)).untilAsserted(() -> {
            context.send("GET", "/api/v1/assistant/projects/{projectId}/proposal-insights?sort=fit", null, token,
                    null);
            assertThat(context.lastStatus()).as(context.lastBody()).isEqualTo(200);
            List<String> statuses = context.read("$[*].status");
            assertThat(statuses).containsOnly(status);
        });
    }

    @Then("the feedback of the proposal is available for {string}")
    public void theFeedbackIsAvailable(String student) {
        var token = context.actor(student).token();
        await().atMost(Duration.ofSeconds(10)).untilAsserted(() -> {
            context.send("GET", "/api/v1/assistant/proposals/{proposalId}/feedback", null, token, null);
            assertThat(context.lastStatus()).as(context.lastBody()).isEqualTo(200);
        });
    }
}
