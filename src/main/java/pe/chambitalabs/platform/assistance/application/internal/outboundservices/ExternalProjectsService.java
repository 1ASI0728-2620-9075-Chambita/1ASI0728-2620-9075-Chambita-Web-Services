package pe.chambitalabs.platform.assistance.application.internal.outboundservices;

import org.springframework.stereotype.Service;
import pe.chambitalabs.platform.projects.interfaces.acl.ProjectsContextFacade;
import pe.chambitalabs.platform.projects.interfaces.acl.ProjectsContextFacade.ProjectSnapshot;
import pe.chambitalabs.platform.projects.interfaces.acl.ProjectsContextFacade.ProposalSnapshot;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** ACL towards Projects: project, proposals and owner. */
@Service
public class ExternalProjectsService {

    private final ProjectsContextFacade projectsContextFacade;

    public ExternalProjectsService(ProjectsContextFacade projectsContextFacade) {
        this.projectsContextFacade = projectsContextFacade;
    }

    public Optional<ProjectSnapshot> fetchProject(UUID projectId) {
        return projectsContextFacade.fetchProjectSnapshot(projectId);
    }

    public Optional<ProposalSnapshot> fetchProposalSnapshot(UUID proposalId) {
        return projectsContextFacade.fetchProposalSnapshot(proposalId);
    }

    public List<ProposalSnapshot> fetchProposals(UUID projectId) {
        return projectsContextFacade.fetchProposalSnapshots(projectId);
    }

    public boolean isProjectOwner(UUID projectId, UUID userId) {
        return projectsContextFacade.isProjectOwner(projectId, userId);
    }
}
