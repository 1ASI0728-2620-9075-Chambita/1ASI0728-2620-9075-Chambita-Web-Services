package pe.chambitalabs.platform.assistance.domain;

import org.junit.jupiter.api.Test;
import pe.chambitalabs.platform.assistance.domain.model.aggregates.AssistantUsage;
import pe.chambitalabs.platform.shared.domain.exceptions.BusinessRuleException;

import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AssistantUsageTest {

    @Test
    void stopsAtTheDailyLimit() {
        var usage = new AssistantUsage(UUID.randomUUID(), LocalDate.now(), 2);
        usage.registerRequest();
        usage.registerRequest();
        assertThat(usage.hasQuota()).isFalse();
        assertThatThrownBy(usage::registerRequest).isInstanceOf(BusinessRuleException.class);
        assertThat(usage.getRequestCount()).isEqualTo(2);
    }
}
