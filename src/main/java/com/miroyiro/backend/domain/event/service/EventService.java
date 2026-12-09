package com.miroyiro.backend.domain.event.service;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.miroyiro.backend.domain.anime.entity.Anime;
import com.miroyiro.backend.domain.anime.repository.AnimeRepository;
import com.miroyiro.backend.domain.artist.entity.Artist;
import com.miroyiro.backend.domain.artist.repository.ArtistRepository;
import com.miroyiro.backend.domain.calendar.entity.UserCalendar;
import com.miroyiro.backend.domain.calendar.repository.UserCalendarRepository;
import com.miroyiro.backend.domain.event.dto.response.EventDetailResponse;
import com.miroyiro.backend.domain.event.dto.response.EventListResponse;
import com.miroyiro.backend.domain.event.entity.Event;
import com.miroyiro.backend.domain.event.repository.EventRepository;
import com.miroyiro.backend.domain.event.repository.specification.EventSpecification;
import com.miroyiro.backend.global.error.BusinessException;
import com.miroyiro.backend.global.error.ErrorCode;

@Service
@Transactional(readOnly = true)
public class EventService {

    private static final ZoneOffset KST = ZoneOffset.ofHours(9);

    private static final Set<String> CATEGORIES = Set.of(
            "jpop", "anime"
    );

    private static final Set<String> TYPES = Set.of(
            "concert",
            "popup",
            "collabo_cafe",
            "fair",
            "exhibition",
            "etc"
    );

    private static final Set<String> STATUSES = Set.of(
            "upcoming",
            "ongoing",
            "ended"
    );

    private final EventRepository eventRepository;
    private final ArtistRepository artistRepository;
    private final AnimeRepository animeRepository;
    private final UserCalendarRepository userCalendarRepository;

    public EventService(
            EventRepository eventRepository,
            ArtistRepository artistRepository,
            AnimeRepository animeRepository,
            UserCalendarRepository userCalendarRepository
    ) {
        this.eventRepository = eventRepository;
        this.artistRepository = artistRepository;
        this.animeRepository = animeRepository;
        this.userCalendarRepository = userCalendarRepository;
    }

    /**
     * 이벤트 목록 조회.
     */
    public EventListResponse.PageResponse getEvents(
            String category,
            String type,
            String status,
            Long animeId,
            Long artistId,
            String city,
            OffsetDateTime from,
            OffsetDateTime to,
            int page,
            int limit
    ) {

        validateSearch(
                category, type, status,
                animeId, artistId, city,
                from, to, page, limit
        );

        PageRequest pageable = PageRequest.of(
                page - 1,
                limit,
                Sort.by(
                        Sort.Order.asc("startAt"),
                        Sort.Order.asc("id")
                )
        );

        Page<Event> events = eventRepository.findAll(
                EventSpecification.search(
                        category,
                        type,
                        status,
                        animeId,
                        artistId,
                        city,
                        from,
                        to
                ),
                pageable
        );

        // 아티스트 ID 일괄 수집
        Set<Long> artistIds = events.getContent()
                .stream()
                .map(Event::getArtistId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        // 애니 ID 일괄 수집
        Set<Long> animeIds = events.getContent()
                .stream()
                .map(Event::getAnimeId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        // 아티스트 정보 일괄 조회
        Map<Long, Artist> artists = artistRepository
                .findAllById(artistIds)
                .stream()
                .collect(Collectors.toMap(
                        Artist::getId,
                        Function.identity()
                ));

        // 애니 정보 일괄 조회
        Map<Long, Anime> animes = animeRepository
                .findAllById(animeIds)
                .stream()
                .collect(Collectors.toMap(
                        Anime::getId,
                        Function.identity()
                ));

        List<EventListResponse> data = events.getContent()
                .stream()
                .map(event -> toListResponse(
                        event,
                        artists.get(event.getArtistId()),
                        animes.get(event.getAnimeId())
                ))
                .toList();

        EventListResponse.Meta meta =
                new EventListResponse.Meta(
                        page,
                        limit,
                        events.getTotalElements()
                );

        return new EventListResponse.PageResponse(
                data,
                meta
        );
    }

    /**
     * 이벤트 상세 조회.
     * 조회 시 view_count를 1 증가시킨다.
     */
    @Transactional
    public EventDetailResponse getEvent(
            Long eventId,
            Long userId
    ) {

        Event event = eventRepository.findById(eventId)
                .orElseThrow(() ->
                        BusinessException.notFound("Event")
                );

        Artist artist = event.getArtistId() == null
                ? null
                : artistRepository.findById(
                        event.getArtistId()
                ).orElse(null);

        Anime anime = event.getAnimeId() == null
                ? null
                : animeRepository.findById(
                        event.getAnimeId()
                ).orElse(null);

        Long calendarId = null;

        if (userId != null) {
            calendarId = userCalendarRepository
                    .findByUserIdAndEventId(userId, eventId)
                    .map(UserCalendar::getId)
                    .orElse(null);
        }

        // 조회수 원자적 증가
        int updated = eventRepository.incrementViewCount(eventId);

        if (updated == 0) {
            throw BusinessException.notFound("Event");
        }

        return new EventDetailResponse(
                event.getId(),
                event.getCategory(),
                event.getType(),
                event.getTitle(),
                toArtistInfo(artist),
                toAnimeInfo(anime),
                event.getVenue(),
                event.getAddress(),
                event.getCity(),
                event.getCountry(),
                event.getLat(),
                event.getLng(),
                toKst(event.getStartAt()),
                toKst(event.getEndAt()),
                event.isAllDay(),
                event.getStatus(),
                event.isInternational(),
                event.getReservationRequired(),
                event.getPosterUrl(),
                event.getDescription(),
                event.getPriceInfo(),
                event.getTicketUrl(),
                event.getSource(),
                event.getSourceUrl(),
                calendarId
        );
    }

    /**
     * 이벤트 목록 검색 조건 검증.
     */
    private void validateSearch(
            String category,
            String type,
            String status,
            Long animeId,
            Long artistId,
            String city,
            OffsetDateTime from,
            OffsetDateTime to,
            int page,
            int limit
    ) {

        if (category != null && !CATEGORIES.contains(category)) {
            throw invalidRequest("Invalid category");
        }

        if (type != null && !TYPES.contains(type)) {
            throw invalidRequest("Invalid event type");
        }

        if (status != null && !STATUSES.contains(status)) {
            throw invalidRequest("Invalid event status");
        }

        if (animeId != null && animeId <= 0) {
            throw invalidRequest("animeId must be positive");
        }

        if (artistId != null && artistId <= 0) {
            throw invalidRequest("artistId must be positive");
        }

        if (city != null && (city.isBlank() || city.length() > 50)) {
            throw invalidRequest("Invalid city");
        }

        if (from != null && to != null && !from.isBefore(to)) {
            throw invalidRequest("from must be before to");
        }

        if (page < 1) {
            throw invalidRequest("page must be at least 1");
        }

        if (limit < 1 || limit > 100) {
            throw invalidRequest("limit must be between 1 and 100");
        }
    }

    /**
     * Event 엔티티를 목록 응답 DTO로 변환.
     */
    private EventListResponse toListResponse(
            Event event,
            Artist artist,
            Anime anime
    ) {
        return new EventListResponse(
                event.getId(),
                event.getCategory(),
                event.getType(),
                event.getTitle(),
                toArtistInfo(artist),
                toAnimeInfo(anime),
                event.getVenue(),
                event.getCity(),
                event.getLat(),
                event.getLng(),
                toKst(event.getStartAt()),
                toKst(event.getEndAt()),
                event.getStatus(),
                event.getPosterUrl(),
                event.getSource(),
                event.getSourceUrl()
        );
    }

    private EventListResponse.ArtistInfo toArtistInfo(
            Artist artist
    ) {
        if (artist == null) {
            return null;
        }

        return new EventListResponse.ArtistInfo(
                artist.getId(),
                artist.getName()
        );
    }

    private EventListResponse.AnimeInfo toAnimeInfo(
            Anime anime
    ) {
        if (anime == null) {
            return null;
        }

        return new EventListResponse.AnimeInfo(
                anime.getId(),
                anime.getTitleKo()
        );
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
