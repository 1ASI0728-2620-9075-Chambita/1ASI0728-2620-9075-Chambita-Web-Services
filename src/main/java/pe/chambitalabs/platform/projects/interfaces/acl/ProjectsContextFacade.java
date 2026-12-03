package pe.chambitalabs.platform.projects.interfaces.acl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.chambitalabs.platform.projects.domain.model.aggregates.Project;
import pe.chambitalabs.platform.projects.domain.model.entities.Proposal;
import pe.chambitalabs.platform.projects.infrastructure.persistence.jpa.repositories.ProjectRepository;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Exposes the data of projects and proposals, and the project owner, to other contexts (Assistance). */
@Service
@Transactional(readOnly = true)
public class ProjectsContextFacade {

    private final ProjectRepository projectRepository;

    public ProjectsContextFacade(ProjectRepository projectRepository) {
        this.projectRepository = projectRepository;
    }

    public Optional<ProjectSnapshot> fetchProjectSnapshot(UUID projectId) {
        return projectRepository.findById(projectId).map(ProjectsContextFacade::toProjectSnapshot);
    }

    public Optional<ProposalSnapshot> fetchProposalSnapshot(UUID proposalId) {
        return projectRepository.findByProposalId(proposalId).flatMap(project -> project.findProposal(proposalId)
                .map(proposal -> toProposalSnapshot(project, proposal)));
    }

    /** Proposals of a project in the order they were sent. */
    public List<ProposalSnapshot> fetchProposalSnapshots(UUID projectId) {
        return projectRepository.findById(projectId)
                .map(project -> project.getProposals().stream().map(proposal -> toProposalSnapshot(project, proposal))
                        .toList())
                .orElse(List.of());
    }

    public boolean isProjectOwner(UUID projectId, UUID userId) {
        return projectRepository.findById(projectId).map(project -> project.isOwnedBy(userId)).orElse(false);
    }

    private static ProjectSnapshot toProjectSnapshot(Project project) {
        return new ProjectSnapshot(project.getId(), project.getClientId(), project.getTitle(), project.getDescription(),
                project.getCategory().name(), List.copyOf(project.getRequiredSkills()),
                List.copyOf(project.getDeliverables()), project.getBudget().amount(), project.getDeadline(),
                project.getStatus().name());
    }

    private static ProposalSnapshot toProposalSnapshot(Project project, Proposal proposal) {
        return new ProposalSnapshot(project.getId(), proposal.getId(), project.getClientId(), proposal.getStudentId(),
                project.getTitle(), project.getDescription(), project.getCategory().name(),
                List.copyOf(project.getRequiredSkills()), List.copyOf(project.getDeliverables()),
                project.getBudget().amount(), project.getDeadline(), proposal.getPrice().amount(),
                proposal.getDeliveryDays(), proposal.getMessage(), proposal.getStatus().name(),
                proposal.getCreatedAt());
    }

    /** Read-only view of a project. */
    public record ProjectSnapshot(UUID projectId, UUID clientId, String title, String description, String category,
                                  List<String> requiredSkills, List<String> deliverables, BigDecimal budget,
                                  LocalDate deadline, String status) {
    }

    /** Read-only view of a proposal and its project. */
    public record ProposalSnapshot(UUID projectId, UUID proposalId, UUID clientId, UUID studentId, String title,
                                   String description, String category, List<String> requiredSkills,
                                   List<String> deliverables, BigDecimal budget, LocalDate deadline, BigDecimal price,
                                   int deliveryDays, String message, String status, Instant submittedAt) {
    }
}
