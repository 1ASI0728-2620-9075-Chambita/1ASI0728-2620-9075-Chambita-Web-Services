package pe.chambitalabs.platform.assistance.application.internal.outboundservices;

import org.springframework.stereotype.Service;
import pe.chambitalabs.platform.profiles.interfaces.acl.ProfilesContextFacade;
import pe.chambitalabs.platform.profiles.interfaces.acl.ProfilesContextFacade.StudentSnapshot;

import java.util.Optional;
import java.util.UUID;

/** ACL towards Profiles: skills, rating and certificates of a student. */
@Service("assistanceExternalProfilesService")
public class ExternalProfilesService {

    private final ProfilesContextFacade profilesContextFacade;

    public ExternalProfilesService(ProfilesContextFacade profilesContextFacade) {
        this.profilesContextFacade = profilesContextFacade;
    }

    public Optional<StudentSnapshot> fetchStudentSnapshot(UUID studentId) {
        return profilesContextFacade.fetchStudentSnapshot(studentId);
    }
}
