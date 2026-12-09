package com.miroyiro.backend.domain.event.service;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import jakarta.persistence.EntityManager;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.miroyiro.backend.domain.anime.repository.AnimeRepository;
import com.miroyiro.backend.domain.artist.repository.ArtistRepository;
import com.miroyiro.backend.domain.event.dto.request.EventCreateRequest;
import com.miroyiro.backend.domain.event.dto.request.EventUpdateRequest;
import com.miroyiro.backend.domain.event.dto.response.EventCreateResponse;
import com.miroyiro.backend.domain.event.dto.response.EventUpdateResponse;
import com.miroyiro.backend.domain.event.dto.response.EventDeleteResponse;
import com.miroyiro.backend.domain.event.entity.Event;
import com.miroyiro.backend.domain.event.repository.EventRepository;
import com.miroyiro.backend.global.error.BusinessException;
import com.miroyiro.backend.global.error.ErrorCode;

@Service
@Transactional
public class AdminEventService {

    private static final ZoneOffset KST = ZoneOffset.ofHours(9);

    private final EventRepository eventRepository;
    private final ArtistRepository artistRepository;
    private final AnimeRepository animeRepository;
    private final EntityManager entityManager;

    public AdminEventService(
            EventRepository eventRepository,
            ArtistRepository artistRepository,
            AnimeRepository animeRepository,
            EntityManager entityManager
    ) {
        this.eventRepository = eventRepository;
        this.artistRepository = artistRepository;
        this.animeRepository = animeRepository;
        this.entityManager = entityManager;
    }

    /**
     * 관리자 이벤트 수동 등록.
     */
    public EventCreateResponse createEvent(
            Long adminId,
            EventCreateRequest request
    ) {

        // 후보 큐 연동은 ScrapClient 구현 이후 지원
        if (request.processedItemId() != null) {
            throw invalidRequest(
                    "Candidate publishing is not supported yet"
            );
        }

        validateReferences(
                request.artistId(),
                request.animeId()
        );

        validateDates(
                request.startAt(),
                request.endAt()
        );

        validateSourceUrl(request.sourceUrl());

        Event event = new Event("manual", null);

        event.setCategory(request.category());
        event.setType(request.type());
        event.setTitle(request.title());
        event.setArtistId(request.artistId());
        event.setAnimeId(request.animeId());
        event.setVenue(request.venue());
        event.setAddress(request.address());
        event.setCity(request.city());
        event.setLat(request.lat());
        event.setLng(request.lng());
        event.setStartAt(request.startAt());
        event.setEndAt(request.endAt());
        event.setAllDay(Boolean.TRUE.equals(request.allDay()));
        event.setReservationRequired(request.reservationRequired());
        event.setPosterUrl(request.posterUrl());
        event.setTicketUrl(request.ticketUrl());
        event.setSourceUrl(request.sourceUrl());
        event.setCreatedBy(adminId);

        event.setCountry("KR");
        event.setInternational(false);
        event.setStatus("upcoming");

        Event saved = eventRepository.saveAndFlush(event);

        // DB에서 생성된 created_at 조회
        entityManager.refresh(saved);

        return new EventCreateResponse(
                saved.getId(),
                toKst(saved.getCreatedAt())
        );
    }

    /**
     * 관리자 이벤트 부분 수정.
     */
    public EventUpdateResponse updateEvent(
            Long eventId,
            EventUpdateRequest request
    ) {

        Event event = findEvent(eventId);

        if (request.isEmpty()) {
            throw invalidRequest(
                    "At least one field must be provided"
            );
        }

        // 기존 값과 변경할 값을 합쳐 날짜 검증
        OffsetDateTime startAt = request.hasField("start_at")
                ? request.startAt()
                : event.getStartAt();

        OffsetDateTime endAt = request.hasField("end_at")
                ? request.endAt()
                : event.getEndAt();

        validateDates(startAt, endAt);

        if (request.hasField("title")) {
            event.setTitle(request.title());
        }

        if (request.hasField("venue")) {
            event.setVenue(request.venue());
        }

        if (request.hasField("address")) {
            event.setAddress(request.address());
        }

        if (request.hasField("city")) {
            event.setCity(request.city());
        }

        if (request.hasField("lat")) {
            event.setLat(request.lat());
        }

        if (request.hasField("lng")) {
            event.setLng(request.lng());
        }

        if (request.hasField("start_at")) {
            event.setStartAt(request.startAt());
        }

        if (request.hasField("end_at")) {
            event.setEndAt(request.endAt());
        }

        if (request.hasField("status")) {
            event.setStatus(request.status());
        }

        if (request.hasField("source_url")) {
            validateSourceUrl(request.sourceUrl());
            event.setSourceUrl(request.sourceUrl());
        }

        Event saved = eventRepository.saveAndFlush(event);

        // DB 트리거가 갱신한 updated_at 조회
        entityManager.refresh(saved);

        return new EventUpdateResponse(
                saved.getId(),
                toKst(saved.getUpdatedAt())
        );
    }

    /**
     * 관리자 이벤트 삭제.
     */
    public EventDeleteResponse deleteEvent(Long eventId) {

        Event event = findEvent(eventId);

        eventRepository.delete(event);
        eventRepository.flush();

        return new EventDeleteResponse(true);
    }

    /**
     * 이벤트 존재 여부 확인.
     */
    private Event findEvent(Long eventId) {
        return eventRepository.findById(eventId)
                .orElseThrow(() ->
                        BusinessException.notFound("Event")
                );
    }

    /**
     * 연결할 아티스트 및 애니 존재 여부 확인.
     */
    private void validateReferences(
            Long artistId,
            Long animeId
    ) {

        if (artistId != null
                && !artistRepository.existsById(artistId)) {
            throw invalidRequest("Artist not found");
        }

        if (animeId != null
                && !animeRepository.existsById(animeId)) {
            throw invalidRequest("Anime not found");
        }
    }

    /**
     * 이벤트 시작·종료 시간 검증.
     */
    private void validateDates(
            OffsetDateTime startAt,
            OffsetDateTime endAt
    ) {

        if (startAt == null) {
            throw invalidRequest("start_at is required");
        }

        if (endAt != null && endAt.isBefore(startAt)) {
            throw invalidRequest(
                    "end_at must not be before start_at"
            );
        }
    }

    /**
     * 이벤트 출처 URL 필수값 검증.
     */
    private void validateSourceUrl(String sourceUrl) {

        if (sourceUrl == null || sourceUrl.isBlank()) {
            throw invalidRequest("source_url is required");
        }
    }

    private OffsetDateTime toKst(OffsetDateTime value) {
        return value == null
                ? null
                : value.withOffsetSameInstant(KST);
    }

    private BusinessException invalidRequest(String message) {
        return new BusinessException(
                ErrorCode.INVALID_REQUEST,
                message
        );
    }
}
