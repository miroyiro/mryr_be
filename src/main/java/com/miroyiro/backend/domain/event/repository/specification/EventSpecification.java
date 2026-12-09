package com.miroyiro.backend.domain.event.repository.specification;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.criteria.Predicate;

import org.springframework.data.jpa.domain.Specification;

import com.miroyiro.backend.domain.event.entity.Event;

public final class EventSpecification {

    private EventSpecification() {
    }

    /**
     * 이벤트 목록 동적 검색 조건.
     */
    public static Specification<Event> search(
            String category,
            String type,
            String status,
            Long animeId,
            Long artistId,
            String city,
            OffsetDateTime from,
            OffsetDateTime to
    ) {

        return (root, query, cb) -> {

            List<Predicate> predicates = new ArrayList<>();

            // 카테고리
            if (category != null) {
                predicates.add(
                        cb.equal(root.get("category"), category)
                );
            }

            // 이벤트 유형
            if (type != null) {
                predicates.add(
                        cb.equal(root.get("type"), type)
                );
            } else {
                predicates.add(
                        root.get("type").in(
                                "concert",
                                "popup",
                                "collabo_cafe",
                                "fair",
                                "exhibition",
                                "etc"
                        )
                );
            }

            // 이벤트 상태
            if (status != null) {
                predicates.add(
                        cb.equal(root.get("status"), status)
                );
            }

            // 애니 ID
            if (animeId != null) {
                predicates.add(
                        cb.equal(root.get("animeId"), animeId)
                );
            }

            // 아티스트 ID
            if (artistId != null) {
                predicates.add(
                        cb.equal(root.get("artistId"), artistId)
                );
            }

            // 지역
            if (city != null) {
                predicates.add(
                        cb.equal(root.get("city"), city)
                );
            }

            // 검색 시작 시간
            if (from != null) {
                predicates.add(
                        cb.greaterThanOrEqualTo(
                                cb.coalesce(
                                        root.<OffsetDateTime>get("endAt"),
                                        root.<OffsetDateTime>get("startAt")
                                ),
                                from
                        )
                );
            }

            // 검색 종료 시간 (미포함)
            if (to != null) {
                predicates.add(
                        cb.lessThan(
                                root.<OffsetDateTime>get("startAt"),
                                to
                        )
                );
            }

            return cb.and(
                    predicates.toArray(new Predicate[0])
            );
        };
    }
}
