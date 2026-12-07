package com.miroyiro.backend.domain.event.controller;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeParseException;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.miroyiro.backend.domain.event.dto.response.EventDetailResponse;
import com.miroyiro.backend.domain.event.dto.response.EventListResponse;
import com.miroyiro.backend.domain.event.service.EventService;
import com.miroyiro.backend.global.error.BusinessException;
import com.miroyiro.backend.global.error.ErrorCode;

@RestController
@RequestMapping("/api/events")
public class EventController {

    private static final ZoneOffset KST = ZoneOffset.ofHours(9);

    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    /**
     * 이벤트 목록 조회.
     * 비로그인 사용자도 조회 가능.
     */
    @GetMapping
    public EventListResponse.PageResponse getEvents(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long animeId,
            @RequestParam(required = false) Long artistId,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int limit
    ) {

        OffsetDateTime fromDateTime = parseDateTime(
                from, false, "from"
        );

        OffsetDateTime toDateTime = parseDateTime(
                to, true, "to"
        );

        return eventService.getEvents(
                category,
                type,
                status,
                animeId,
                artistId,
                city,
                fromDateTime,
                toDateTime,
                page,
                limit
        );
    }

    /**
     * 이벤트 상세 조회.
     * 로그인 사용자는 캘린더 등록 여부도 반환.
     */
    @GetMapping("/{id}")
    public EventDetailResponse.DetailResponse getEvent(
            @PathVariable Long id,
            Authentication authentication
    ) {

        if (id <= 0) {
            throw BusinessException.notFound("Event");
        }

        Long userId = resolveUserId(authentication);

        EventDetailResponse data = eventService.getEvent(
                id,
                userId
        );

        return new EventDetailResponse.DetailResponse(data);
    }

    /**
     * 비로그인 사용자는 null,
     * 로그인 사용자는 JWT 인증 사용자 ID 반환.
     */
    private Long resolveUserId(
            Authentication authentication
    ) {

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            return null;
        }

        try {
            return Long.valueOf(authentication.getName());
        } catch (NumberFormatException e) {
            throw new BusinessException(
                    ErrorCode.UNAUTHORIZED,
                    "Invalid authenticated user"
            );
        }
    }

    /**
     * 날짜 또는 ISO 8601 날짜·시간 파싱.
     *
     * 날짜만 전달한 경우:
     * from = 해당 날짜 00:00 KST
     * to   = 다음 날짜 00:00 KST (exclusive)
     */
    private OffsetDateTime parseDateTime(
            String value,
            boolean endBoundary,
            String fieldName
    ) {

        if (value == null) {
            return null;
        }

        try {
            return OffsetDateTime.parse(value);
        } catch (DateTimeParseException ignored) {
            // 날짜 형식으로 다시 파싱
        }

        try {
            LocalDate date = LocalDate.parse(value);

            if (endBoundary) {
                date = date.plusDays(1);
            }

            return date.atStartOfDay()
                    .atOffset(KST);

        } catch (java.time.DateTimeException e) {
            throw new BusinessException(
                    ErrorCode.INVALID_REQUEST,
                    "Invalid " + fieldName
                            + ": use YYYY-MM-DD or ISO 8601"
            );
        }
    }
}
