package pe.chambitalabs.platform.assistance.domain.model.aggregates;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import pe.chambitalabs.platform.shared.domain.exceptions.BusinessRuleException;
import pe.chambitalabs.platform.shared.domain.model.aggregates.AuditableAbstractAggregateRoot;

import java.time.LocalDate;
import java.util.UUID;

/** Daily use of the assistant by a user; it limits the cost of the free tier of the model (QA12). */
@Entity
@Table(schema = "assistance", name = "assistant_usage")
public class AssistantUsage extends AuditableAbstractAggregateRoot<AssistantUsage> {

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "usage_date", nullable = false)
    private LocalDate usageDate;

    @Column(name = "request_count", nullable = false)
    private int requestCount;

    @Column(name = "daily_limit", nullable = false)
    private int dailyLimit;

    @Version
    private long version;

    protected AssistantUsage() {
    }

    public AssistantUsage(UUID userId, LocalDate usageDate, int dailyLimit) {
        this.userId = userId;
        this.usageDate = usageDate;
        this.dailyLimit = dailyLimit;
    }

    public boolean hasQuota() {
        return requestCount < dailyLimit;
    }

    public void registerRequest() {
        if (!hasQuota()) {
            throw new BusinessRuleException("assistant.quota-exceeded", dailyLimit);
        }
        requestCount++;
    }

    public UUID getUserId() {
        return userId;
    }

    public LocalDate getUsageDate() {
        return usageDate;
    }

    public int getRequestCount() {
        return requestCount;
    }

    public int getDailyLimit() {
        return dailyLimit;
    }
}
