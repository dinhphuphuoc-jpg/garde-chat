package edu.utah.uauthorbot.repository;

import edu.utah.uauthorbot.model.entities.AuditLog;
import org.springframework.data.repository.CrudRepository;

public interface AuditLogRepository extends CrudRepository<AuditLog, String> {
    void deleteByTimestampBefore(long timestamp);
}