package com.miroyiro.backend.domain.event.controller;

import java.util.Map;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.miroyiro.backend.domain.event.dto.request.EventCreateRequest;
import com.miroyiro.backend.domain.event.dto.request.EventUpdateRequest;
import com.miroyiro.backend.domain.event.dto.response.EventCreateResponse;
import com.miroyiro.backend.domain.event.dto.response.EventUpdateResponse;
import com.miroyiro.backend.domain.event.dto.response.EventDeleteResponse;
import com.miroyiro.backend.domain.event.service.AdminEventService;
import com.miroyiro.backend.global.error.BusinessException;
import com.miroyiro.backend.global.error.ErrorCode;

@RestController
@RequestMapping("/api/admin/events")
public class AdminEventController {

    private final AdminEventService adminEventService;

    public AdminEventController(
            AdminEventService adminEventService
    ) {
        this.adminEventService = adminEventService;
    }

    /**
     * 관리자 이벤트 수동 등록.
     */
    @PostMapping
    public ResponseEntity<Map<String, EventCreateResponse>> createEvent(
            @Valid @RequestBody EventCreateRequest request,
            Authentication authentication
    ) {

        Long adminId = requireAdmin(authentication);

        EventCreateResponse data =
                adminEventService.createEvent(
                        adminId,
                        request
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(Map.of("data", data));
    }

    /**
     * 관리자 이벤트 부분 수정.
     */
    @PatchMapping("/{id}")
    public ResponseEntity<Map<String, EventUpdateResponse>> updateEvent(
            @PathVariable Long id,
            @Valid @RequestBody EventUpdateRequest request,
            Authentication authentication
    ) {

        requireAdmin(authentication);
        validateEventId(id);

        EventUpdateResponse data =
                adminEventService.updateEvent(
                        id,
                        request
                );

        return ResponseEntity.ok(
                Map.of("data", data)
        );
    }

    /**
     * 관리자 이벤트 삭제.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<EventDeleteResponse> deleteEvent(
            @PathVariable Long id,
            Authentication authentication
    ) {

        requireAdmin(authentication);
        validateEventId(id);

        EventDeleteResponse response =
                adminEventService.deleteEvent(id);

        return ResponseEntity.ok(response);
    }

    /**
     * 관리자 인증 및 권한 확인.
     */
    private Long requireAdmin(
            Authentication authentication
    ) {

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {

            throw new BusinessException(
                    ErrorCode.UNAUTHORIZED
            );
        }

        boolean isAdmin = authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        "ROLE_ADMIN".equals(
                                authority.getAuthority()
                        )
                );

        if (!isAdmin) {
            throw new BusinessException(
                    ErrorCode.FORBIDDEN
            );
        }

        try {
            return Long.valueOf(
                    authentication.getName()
            );
        } catch (NumberFormatException e) {
            throw new BusinessException(
                    ErrorCode.UNAUTHORIZED,
                    "Invalid authenticated user"
            );
        }
    }

    /**
     * 이벤트 ID 검증.
     */
    private void validateEventId(Long id) {
        if (id == null || id <= 0) {
            throw BusinessException.notFound("Event");
        }
    }
}
