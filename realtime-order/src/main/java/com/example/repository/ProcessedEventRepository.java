
package com.example.repository;

import com.example.ProcessedEvent;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProcessedEventRepository
        extends JpaRepository<ProcessedEvent, String> {

    boolean existsByEventId(String eventId);
}
