package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.model.entities.AuditLog;
import edu.utah.uauthorbot.repository.AuditLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
public class AuditLogService {
    private final AuditLogRepository auditLogRepository;

    @Value("${uauthorbot.auditlog.cleanup.older-than-days:30}")
    private long auditLogCleanupDays;
    private final Logger logger = LoggerFactory.getLogger(this.getClass());


    public AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    public void log(String httpMethod, String endpoint, String username, String remoteAddress) {
        AuditLog auditLog = new AuditLog(
                UUID.randomUUID().toString(),
                httpMethod,
                endpoint,
                username,
                remoteAddress,
                Instant.now()
        );
        this.auditLogRepository.save(auditLog);
    }

    /**
     * Scheduled method to delete audit logs older than a specified number of days.
     *
     * This method runs daily at midnight, as defined by the cron expression.
     * It calculates a threshold date based on the current time minus the
     * configured number of days (`auditLogCleanupDays`). Audit logs with a
     * timestamp before this threshold are deleted from the repository.
     * A log entry is created indicating how many days of old logs were removed.
     *
     * Note: If the value of `auditLogCleanupDays` is less than zero, the method
     * will exit without performing any cleanup.
     */
    @Transactional
    @Scheduled(cron = "0 0 0 * * ?")
    public void cleanupOldLogs() {
        if (auditLogCleanupDays < 0) {return;}
        Instant thresholdDate = Instant.now().minusSeconds(auditLogCleanupDays * 24 * 60 * 60); // 30 days in seconds
        auditLogRepository.deleteByTimestampBefore(thresholdDate.toEpochMilli());
        logger.info("Cron job info: Deleted all audit logs older than "+auditLogCleanupDays+" days.");
    }
}
