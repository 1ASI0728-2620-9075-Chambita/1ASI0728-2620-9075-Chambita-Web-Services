package pe.chambitalabs.platform.assistance.application.internal.commandservices;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;
import pe.chambitalabs.platform.assistance.application.internal.outboundservices.ExternalProfilesService;
import pe.chambitalabs.platform.assistance.application.internal.outboundservices.ExternalProjectsService;
import pe.chambitalabs.platform.assistance.application.internal.outboundservices.LanguageModelException;
import pe.chambitalabs.platform.assistance.application.internal.outboundservices.LanguageModelService;
import pe.chambitalabs.platform.assistance.application.internal.outboundservices.LanguageModelService.LanguageModelResult;
import pe.chambitalabs.platform.assistance.application.internal.prompts.PersonalDataMasker;
import pe.chambitalabs.platform.assistance.application.internal.prompts.PromptCatalog;
import pe.chambitalabs.platform.assistance.domain.model.aggregates.AiInteraction;
import pe.chambitalabs.platform.assistance.domain.model.aggregates.AssistantUsage;
import pe.chambitalabs.platform.assistance.domain.model.aggregates.ProposalFeedback;
import pe.chambitalabs.platform.assistance.domain.model.aggregates.ProposalInsight;
import pe.chambitalabs.platform.assistance.domain.model.commands.AssistantCommands.AnalyzeProposalCommand;
import pe.chambitalabs.platform.assistance.domain.model.commands.AssistantCommands.GenerateProjectDraftCommand;
import pe.chambitalabs.platform.assistance.domain.model.commands.AssistantCommands.GenerateProposalFeedbackCommand;
import pe.chambitalabs.platform.assistance.domain.model.commands.AssistantCommands.RetryPartialInsightsCommand;
import pe.chambitalabs.platform.assistance.domain.model.commands.AssistantCommands.ReviewProposalCommand;
import pe.chambitalabs.platform.assistance.domain.model.valueobjects.AssistantFeature;
import pe.chambitalabs.platform.assistance.domain.model.valueobjects.BudgetRange;
import pe.chambitalabs.platform.assistance.domain.model.valueobjects.FitInputs;
import pe.chambitalabs.platform.assistance.domain.model.valueobjects.FitScore;
import pe.chambitalabs.platform.assistance.domain.model.valueobjects.InsightStatus;
import pe.chambitalabs.platform.assistance.domain.model.valueobjects.InteractionOutcome;
import pe.chambitalabs.platform.assistance.domain.model.valueobjects.PriceAssessment;
import pe.chambitalabs.platform.assistance.domain.model.valueobjects.ProjectDraft;
import pe.chambitalabs.platform.assistance.domain.model.valueobjects.ProposalReview;
import pe.chambitalabs.platform.assistance.domain.services.AssistantCommandService;
import pe.chambitalabs.platform.assistance.infrastructure.persistence.jpa.repositories.AiInteractionRepository;
import pe.chambitalabs.platform.assistance.infrastructure.persistence.jpa.repositories.AssistantUsageRepository;
import pe.chambitalabs.platform.assistance.infrastructure.persistence.jpa.repositories.ProposalFeedbackRepository;
import pe.chambitalabs.platform.assistance.infrastructure.persistence.jpa.repositories.ProposalInsightRepository;
import pe.chambitalabs.platform.profiles.interfaces.acl.ProfilesContextFacade.StudentSnapshot;
import pe.chambitalabs.platform.projects.interfaces.acl.ProjectsContextFacade.ProposalSnapshot;
import pe.chambitalabs.platform.shared.domain.exceptions.BadRequestException;
import pe.chambitalabs.platform.shared.domain.exceptions.BusinessRuleException;
import pe.chambitalabs.platform.shared.domain.exceptions.ResourceNotFoundException;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Checks the quota, builds the request without personal data, calls the model, calculates the fit
 * score and stores the results. It never publishes, sends, accepts or declines for the user, and the
 * main flow keeps working when the model does not answer. The calls to the model run outside of
 * database transactions so a slow answer does not hold a connection.
 */
@Service
public class AssistantCommandServiceImpl implements AssistantCommandService {

    private static final Logger LOGGER = LoggerFactory.getLogger(AssistantCommandServiceImpl.class);
    private static final ZoneId LIMA = ZoneId.of("America/Lima");
    private static final Set<String> CATEGORIES = Set.of("GRAPHIC_DESIGN", "SOFTWARE_DEVELOPMENT",
            "DIGITAL_MARKETING", "COPYWRITING");
    private static final int MAX_ATTEMPTS = 3;

    private final LanguageModelService languageModel;
    private final PromptCatalog prompts;
    private final PersonalDataMasker masker;
    private final ExternalProjectsService projects;
    private final ExternalProfilesService profiles;
    private final ProposalInsightRepository insightRepository;
    private final ProposalFeedbackRepository feedbackRepository;
    private final AssistantUsageRepository usageRepository;
    private final AiInteractionRepository interactionRepository;
    private final ObjectMapper objectMapper;
    private final Clock clock;
    private final int dailyLimit;

    public AssistantCommandServiceImpl(LanguageModelService languageModel, PromptCatalog prompts,
                                       PersonalDataMasker masker, ExternalProjectsService projects,
                                       ExternalProfilesService profiles, ProposalInsightRepository insightRepository,
                                       ProposalFeedbackRepository feedbackRepository,
                                       AssistantUsageRepository usageRepository,
                                       AiInteractionRepository interactionRepository, ObjectMapper objectMapper,
                                       Clock clock, @Value("${chambita.assistant.daily-limit:20}") int dailyLimit) {
        this.languageModel = languageModel;
        this.prompts = prompts;
        this.masker = masker;
        this.projects = projects;
        this.profiles = profiles;
        this.insightRepository = insightRepository;
        this.feedbackRepository = feedbackRepository;
        this.usageRepository = usageRepository;
        this.interactionRepository = interactionRepository;
        this.objectMapper = objectMapper;
        this.clock = clock;
        this.dailyLimit = dailyLimit;
    }

    // ---------- Project draft (US39, TS28) ----------

    @Override
    public ProjectDraft handle(GenerateProjectDraftCommand command) {
        var description = command.description() == null ? "" : command.description().trim();
        if (description.length() < 15) {
            throw new BadRequestException("assistant.description-too-short");
        }
        requireModel();
        registerRequest(command.clientId());
        var input = objectMapper.createObjectNode();
        input.put("necesidad", masker.mask(description));
        input.putArray("categoriasPermitidas").addAll(CATEGORIES.stream().sorted()
                .map(objectMapper.getNodeFactory()::stringNode).toList());
        var output = call(command.clientId(), AssistantFeature.PROJECT_DRAFT, input);
        var category = text(output, "category");
        var draft = new ProjectDraft(text(output, "title"), text(output, "description"),
                CATEGORIES.contains(category) ? category : null, list(output, "deliverables", 6),
                list(output, "skills", 6), budget(output), positiveOrNull(output, "suggestedDeliveryDays"),
                list(output, "followUpQuestions", 3));
        return draft.isSufficient() ? draft : new ProjectDraft(null, null, null, List.of(), List.of(), null, null,
                draft.followUpQuestions());
    }

    // ---------- Proposal coach (US41, TS30) ----------

    @Override
    public ProposalReview handle(ReviewProposalCommand command) {
        var project = projects.fetchProject(command.projectId())
                .orElseThrow(() -> new ResourceNotFoundException("projects.project.not-found"));
        if (command.price() == null || command.price().signum() <= 0 || command.deliveryDays() <= 0) {
            throw new BadRequestException("assistant.proposal-incomplete");
        }
        requireModel();
        registerRequest(command.studentId());
        var assessment = PriceAssessment.of(command.price(), project.budget());
        var input = objectMapper.createObjectNode();
        var projectNode = input.putObject("proyecto");
        projectNode.put("titulo", project.title());
        projectNode.put("descripcion", masker.mask(project.description()));
        projectNode.put("categoria", project.category());
        projectNode.putArray("entregables").addAll(texts(project.deliverables()));
        projectNode.putArray("habilidades").addAll(texts(project.requiredSkills()));
        projectNode.put("presupuesto", project.budget());
        projectNode.put("fechaLimite", project.deadline().toString());
        var proposalNode = input.putObject("propuesta");
        proposalNode.put("precio", command.price());
        proposalNode.put("diasDeEntrega", command.deliveryDays());
        proposalNode.put("mensaje", masker.mask(command.message()));
        proposalNode.put("evaluacionDePrecio", assessment.name());
        var output = call(command.studentId(), AssistantFeature.PROPOSAL_REVIEW, input);
        return new ProposalReview(list(output, "suggestions", 4), assessment,
                output.path("coversDeliverables").asBoolean(false));
    }

    // ---------- Proposal insight (US40, TS29) ----------

    @Override
    public void handle(AnalyzeProposalCommand command) {
        var proposal = projects.fetchProposalSnapshot(command.proposalId()).orElse(null);
        if (proposal == null) {
            return;
        }
        var student = profiles.fetchStudentSnapshot(proposal.studentId()).orElse(null);
        var insight = insightRepository.findByProposalId(proposal.proposalId()).orElse(null);
        if (insight == null) {
            insight = new ProposalInsight(proposal.proposalId(), proposal.projectId(), proposal.clientId(),
                    proposal.studentId(), fitScore(proposal, student));
            try {
                insight = insightRepository.save(insight);
            } catch (DataIntegrityViolationException duplicated) {
                return;
            }
        }
        if (insight.getStatus() == InsightStatus.COMPLETED) {
            return;
        }
        explain(insight, proposal, student);
    }

    @Override
    public int handle(RetryPartialInsightsCommand command) {
        if (!languageModel.isConfigured()) {
            return 0;
        }
        int completed = 0;
        for (var insight : insightRepository.findTop20ByStatusAndAttemptsLessThan(InsightStatus.PARTIAL,
                MAX_ATTEMPTS)) {
            var proposal = projects.fetchProposalSnapshot(insight.getProposalId()).orElse(null);
            if (proposal == null || !"PENDING".equals(proposal.status())) {
                continue;
            }
            explain(insight, proposal, profiles.fetchStudentSnapshot(proposal.studentId()).orElse(null));
            completed += insight.getStatus() == InsightStatus.COMPLETED ? 1 : 0;
        }
        return completed;
    }

    /** Deterministic fit score shared by the analysis and the list of proposals. */
    public static FitScore fitScore(ProposalSnapshot proposal, StudentSnapshot student) {
        var submittedOn = LocalDate.ofInstant(proposal.submittedAt(), LIMA);
        return FitScore.calculate(new FitInputs(proposal.requiredSkills(), proposal.category(),
                student == null ? List.of() : student.skills(),
                student == null ? List.of() : student.serviceCategories(),
                student == null ? 0 : student.certificateCount(),
                student == null ? null : student.ratingAverage(), student == null ? 0 : student.ratingCount(),
                proposal.price(), proposal.budget(), submittedOn.plusDays(proposal.deliveryDays()),
                proposal.deadline()));
    }

    private void explain(ProposalInsight insight, ProposalSnapshot proposal, StudentSnapshot student) {
        if (!languageModel.isConfigured()) {
            insight.markPartial();
            insightRepository.save(insight);
            return;
        }
        var input = objectMapper.createObjectNode();
        var projectNode = input.putObject("proyecto");
        projectNode.put("titulo", proposal.title());
        projectNode.put("descripcion", masker.mask(proposal.description()));
        projectNode.putArray("habilidadesRequeridas").addAll(texts(proposal.requiredSkills()));
        projectNode.putArray("entregables").addAll(texts(proposal.deliverables()));
        projectNode.put("presupuesto", proposal.budget());
        projectNode.put("fechaLimite", proposal.deadline().toString());
        var studentNode = input.putObject("estudiante");
        studentNode.putArray("habilidades").addAll(texts(student == null ? List.of() : student.skills()));
        studentNode.put("certificadosEmitidos", student == null ? 0 : student.certificateCount());
        studentNode.put("calificacionPromedio", student == null || student.ratingCount() == 0
                ? null : student.ratingAverage());
        var proposalNode = input.putObject("propuesta");
        proposalNode.put("precio", proposal.price());
        proposalNode.put("diasDeEntrega", proposal.deliveryDays());
        proposalNode.put("mensaje", masker.mask(proposal.message()));
        var fit = insight.getFitScore();
        var fitNode = input.putObject("puntajeDeAjuste");
        fitNode.put("total", fit.value());
        fitNode.put("habilidades", fit.skills() + "/" + FitScore.SKILLS_WEIGHT);
        fitNode.put("experiencia", fit.experience() + "/" + FitScore.EXPERIENCE_WEIGHT);
        fitNode.put("calificacion", fit.rating() + "/" + FitScore.RATING_WEIGHT);
        fitNode.put("precio", fit.price() + "/" + FitScore.PRICE_WEIGHT);
        fitNode.put("plazo", fit.deadline() + "/" + FitScore.DEADLINE_WEIGHT);
        try {
            var output = call(proposal.clientId(), AssistantFeature.PROPOSAL_INSIGHT, input);
            insight.complete(limit(text(output, "summary"), 400), list(output, "strengths", 3),
                    list(output, "concerns", 3), prompts.get(AssistantFeature.PROPOSAL_INSIGHT).version());
        } catch (BusinessRuleException unavailable) {
            insight.markPartial();
        }
        insightRepository.save(insight);
    }

    // ---------- Feedback when not chosen (US42, TS30) ----------

    @Override
    public void handle(GenerateProposalFeedbackCommand command) {
        if (!languageModel.isConfigured() || feedbackRepository.existsByProposalId(command.proposalId())) {
            return;
        }
        var proposal = projects.fetchProposalSnapshot(command.proposalId()).orElse(null);
        if (proposal == null) {
            return;
        }
        var input = objectMapper.createObjectNode();
        var projectNode = input.putObject("proyecto");
        projectNode.put("titulo", proposal.title());
        projectNode.put("descripcion", masker.mask(proposal.description()));
        projectNode.putArray("habilidadesRequeridas").addAll(texts(proposal.requiredSkills()));
        projectNode.putArray("entregables").addAll(texts(proposal.deliverables()));
        projectNode.put("presupuesto", proposal.budget());
        var proposalNode = input.putObject("propuesta");
        proposalNode.put("precio", proposal.price());
        proposalNode.put("diasDeEntrega", proposal.deliveryDays());
        proposalNode.put("mensaje", masker.mask(proposal.message()));
        proposalNode.put("evaluacionDePrecio", PriceAssessment.of(proposal.price(), proposal.budget()).name());
        try {
            var output = call(proposal.studentId(), AssistantFeature.PROPOSAL_FEEDBACK, input);
            var recommendations = list(output, "recommendations", 3);
            if (!recommendations.isEmpty()) {
                feedbackRepository.save(new ProposalFeedback(proposal.proposalId(), proposal.studentId(),
                        proposal.title(), recommendations,
                        prompts.get(AssistantFeature.PROPOSAL_FEEDBACK).version()));
            }
        } catch (BusinessRuleException | DataIntegrityViolationException ignored) {
            LOGGER.info("Feedback for proposal {} was not generated", proposal.proposalId());
        }
    }

    // ---------- Helpers ----------

    private void requireModel() {
        if (!languageModel.isConfigured()) {
            throw new BusinessRuleException("assistant.unavailable");
        }
    }

    private void registerRequest(UUID userId) {
        var today = LocalDate.now(clock.withZone(LIMA));
        var usage = usageRepository.findByUserIdAndUsageDate(userId, today)
                .orElseGet(() -> new AssistantUsage(userId, today, dailyLimit));
        usage.registerRequest();
        usageRepository.save(usage);
    }

    /** One retry when the output is not valid; every call is logged without its text. */
    private JsonNode call(UUID userId, AssistantFeature feature, ObjectNode input) {
        var template = prompts.get(feature);
        var content = objectMapper.writeValueAsString(input);
        LanguageModelException last = null;
        for (int attempt = 1; attempt <= 2; attempt++) {
            try {
                LanguageModelResult result = languageModel.generate(template.systemPrompt(), content,
                        template.schema());
                log(userId, feature, template.version(), result.inputTokens(), result.outputTokens(),
                        result.latencyMs(), InteractionOutcome.SUCCESS);
                return result.output();
            } catch (LanguageModelException exception) {
                log(userId, feature, template.version(), 0, 0, exception.latencyMs(), exception.outcome());
                last = exception;
                if (exception.outcome() != InteractionOutcome.INVALID_OUTPUT) {
                    break;
                }
            }
        }
        LOGGER.warn("Assistant {} failed: {}", feature, last == null ? "" : last.getMessage());
        throw new BusinessRuleException("assistant.unavailable");
    }

    private void log(UUID userId, AssistantFeature feature, String version, int inputTokens, int outputTokens,
                     long latencyMs, InteractionOutcome outcome) {
        try {
            interactionRepository.save(new AiInteraction(userId, feature, version, languageModel.modelName(),
                    inputTokens, outputTokens, latencyMs, outcome));
        } catch (RuntimeException exception) {
            LOGGER.warn("AI interaction not logged: {}", exception.getMessage());
        }
        LOGGER.info("assistant feature={} prompt={} outcome={} inputTokens={} outputTokens={} latencyMs={}",
                feature, version, outcome, inputTokens, outputTokens, latencyMs);
    }

    private List<tools.jackson.databind.JsonNode> texts(List<String> values) {
        return values == null ? List.of() : values.stream()
                .map(value -> (JsonNode) objectMapper.getNodeFactory().stringNode(value)).toList();
    }

    private static String text(JsonNode node, String field) {
        var value = node.path(field);
        return value.isString() && !value.asString().isBlank() ? value.asString().trim() : null;
    }

    private static List<String> list(JsonNode node, String field, int max) {
        var values = new ArrayList<String>();
        for (var item : node.path(field)) {
            if (item.isString() && !item.asString().isBlank() && values.size() < max) {
                values.add(limit(item.asString().trim(), 300));
            }
        }
        return values;
    }

    private static Integer positiveOrNull(JsonNode node, String field) {
        var value = node.path(field);
        return value.isNumber() && value.asInt() > 0 ? value.asInt() : null;
    }

    private static BudgetRange budget(JsonNode node) {
        var min = node.path("budgetMin");
        var max = node.path("budgetMax");
        if (!min.isNumber() || !max.isNumber() || min.asDouble() <= 0 || max.asDouble() < min.asDouble()) {
            return null;
        }
        return new BudgetRange(BigDecimal.valueOf(min.asDouble()), BigDecimal.valueOf(max.asDouble()));
    }

    private static String limit(String value, int max) {
        return value == null || value.length() <= max ? value : value.substring(0, max - 1) + "…";
    }
}
