package edu.utah.uauthorbot.repository;

import edu.utah.uauthorbot.model.entities.SmsMessageLog;
import org.springframework.data.repository.CrudRepository;

import java.util.Optional;

public interface SmsMessageLogRepository extends CrudRepository<SmsMessageLog, String> {
    Optional<SmsMessageLog> findByTwilioPhoneNumberAndUserPhoneNumber(String twilioPhoneNumber, String userPhoneNumber);
    Optional<SmsMessageLog> findById(String id);
}

