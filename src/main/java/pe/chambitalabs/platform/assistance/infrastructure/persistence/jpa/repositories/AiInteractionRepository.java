package pe.chambitalabs.platform.assistance.infrastructure.persistence.jpa.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.chambitalabs.platform.assistance.domain.model.aggregates.AiInteraction;

import java.util.UUID;

public interface AiInteractionRepository extends JpaRepository<AiInteraction, UUID> {
}
