package pe.chambitalabs.platform.assistance.interfaces.rest.resources;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Need of the client written in their own words. */
public record ProjectDraftRequest(@NotBlank @Size(max = 2000) String description) {
}
