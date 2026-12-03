package pe.chambitalabs.platform.assistance.domain.model.aggregates;

import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import pe.chambitalabs.platform.assistance.domain.model.events.ProposalInsightGenerated;
import pe.chambitalabs.platform.assistance.domain.model.valueobjects.FitScore;
import pe.chambitalabs.platform.assistance.domain.model.valueobjects.InsightStatus;
import pe.chambitalabs.platform.shared.domain.model.aggregates.AuditableAbstractAggregateRoot;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Analysis of a proposal for the client: rule-based fit score plus a summary written by the model. */
@Entity
@Table(schema = "assistance", name = "proposal_insights")
public class ProposalInsight extends AuditableAbstractAggregateRoot<ProposalInsight> {

    @Column(name = "proposal_id", nullable = false, unique = true)
    private UUID proposalId;

    @Column(name = "project_id", nullable = false)
    private UUID projectId;

    @Column(name = "client_id", nullable = false)
    private UUID clientId;

    @Column(name = "student_id", nullable = false)
    private UUID studentId;

    @Embedded
    private FitScore fitScore;

    @Column(length = 400)
    private String summary;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(columnDefinition = "text[]", nullable = false)
    private List<String> strengths = new ArrayList<>();

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(columnDefinition = "text[]", nullable = false)
    private List<String> concerns = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private InsightStatus status;

    @Column(name = "prompt_version", length = 40)
    private String promptVersion;

    @Column(nullable = false)
    private int attempts;

    protected ProposalInsight() {
    }

    public ProposalInsight(UUID proposalId, UUID projectId, UUID clientId, UUID studentId, FitScore fitScore) {
        this.proposalId = proposalId;
        this.projectId = projectId;
        this.clientId = clientId;
        this.studentId = studentId;
        this.fitScore = fitScore;
        this.status = InsightStatus.PENDING;
    }

    public void complete(String summary, List<String> strengths, List<String> concerns, String promptVersion) {
        this.summary = summary;
        this.strengths = new ArrayList<>(strengths);
        this.concerns = new ArrayList<>(concerns);
        this.promptVersion = promptVersion;
        this.status = InsightStatus.COMPLETED;
        this.attempts++;
        generated();
    }

    /** The model did not answer: the client still sees the fit score; a later job may retry. */
    public void markPartial() {
        this.status = InsightStatus.PARTIAL;
        this.attempts++;
        generated();
    }

    private void generated() {
        addDomainEvent(new ProposalInsightGenerated(getId(), proposalId, projectId, clientId, fitScore.value(),
                status.name(), Instant.now()));
    }

    public UUID getProposalId() {
        return proposalId;
    }

    public UUID getProjectId() {
        return projectId;
    }

    public UUID getClientId() {
        return clientId;
    }

    public UUID getStudentId() {
        return studentId;
    }

    public FitScore getFitScore() {
        return fitScore;
    }

    public String getSummary() {
        return summary;
    }

    public List<String> getStrengths() {
        return List.copyOf(strengths);
    }

    public List<String> getConcerns() {
        return List.copyOf(concerns);
    }

    public InsightStatus getStatus() {
        return status;
    }

    public String getPromptVersion() {
        return promptVersion;
    }

    public int getAttempts() {
        return attempts;
    }
}
