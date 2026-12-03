package pe.chambitalabs.platform.assistance.domain.model.aggregates;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import pe.chambitalabs.platform.assistance.domain.model.events.ProposalFeedbackGenerated;
import pe.chambitalabs.platform.shared.domain.model.aggregates.AuditableAbstractAggregateRoot;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Recommendations for the student whose proposal was not chosen. */
@Entity
@Table(schema = "assistance", name = "proposal_feedback")
public class ProposalFeedback extends AuditableAbstractAggregateRoot<ProposalFeedback> {

    @Column(name = "proposal_id", nullable = false, unique = true)
    private UUID proposalId;

    @Column(name = "student_id", nullable = false)
    private UUID studentId;

    @Column(name = "project_title", nullable = false, length = 120)
    private String projectTitle;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(columnDefinition = "text[]", nullable = false)
    private List<String> recommendations = new ArrayList<>();

    @Column(name = "prompt_version", nullable = false, length = 40)
    private String promptVersion;

    protected ProposalFeedback() {
    }

    public ProposalFeedback(UUID proposalId, UUID studentId, String projectTitle, List<String> recommendations,
                            String promptVersion) {
        this.proposalId = proposalId;
        this.studentId = studentId;
        this.projectTitle = projectTitle;
        this.recommendations = new ArrayList<>(recommendations);
        this.promptVersion = promptVersion;
        addDomainEvent(new ProposalFeedbackGenerated(getId(), proposalId, studentId, projectTitle, Instant.now()));
    }

    public UUID getProposalId() {
        return proposalId;
    }

    public UUID getStudentId() {
        return studentId;
    }

    public String getProjectTitle() {
        return projectTitle;
    }

    public List<String> getRecommendations() {
        return List.copyOf(recommendations);
    }

    public String getPromptVersion() {
        return promptVersion;
    }
}
