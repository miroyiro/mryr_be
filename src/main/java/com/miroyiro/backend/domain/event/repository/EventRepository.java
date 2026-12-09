package com.miroyiro.backend.domain.event.repository;

import java.util.Optional;

import com.miroyiro.backend.domain.event.entity.Event;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EventRepository
        extends JpaRepository<Event, Long>,
                JpaSpecificationExecutor<Event> {

    Optional<Event> findByProcessedItemId(Long processedItemId);

    Optional<Event> findBySourceAndSourceId(String source, String sourceId);

    /**
     * 이벤트 상세 조회수 증가.
     */
    @Modifying
    @Query("""
            UPDATE Event e
            SET e.viewCount = e.viewCount + 1
            WHERE e.id = :id
            """)
    int incrementViewCount(@Param("id") Long id);
}
