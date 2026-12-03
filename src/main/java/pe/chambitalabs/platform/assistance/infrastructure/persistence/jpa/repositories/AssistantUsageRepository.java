package pe.chambitalabs.platform.assistance.infrastructure.persistence.jpa.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.chambitalabs.platform.assistance.domain.model.aggregates.AssistantUsage;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

public interface AssistantUsageRepository extends JpaRepository<AssistantUsage, UUID> {

    Optional<AssistantUsage> findByUserIdAndUsageDate(UUID userId, LocalDate usageDate);
}
