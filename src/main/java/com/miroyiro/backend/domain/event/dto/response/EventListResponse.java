package com.miroyiro.backend.domain.event.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

@JsonInclude(JsonInclude.Include.ALWAYS)
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record EventListResponse(

        Long id,
        String category,
        String type,
        String title,
        ArtistInfo artist,
        AnimeInfo anime,
        String venue,
        String city,
        BigDecimal lat,
        BigDecimal lng,
        OffsetDateTime startAt,
        OffsetDateTime endAt,
        String status,
        String posterUrl,
        String source,
        String sourceUrl

) {

    public record ArtistInfo(
            Long id,
            String name
    ) {
    }

    @JsonInclude(JsonInclude.Include.ALWAYS)
    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    public record AnimeInfo(
            Long id,
            String titleKo
    ) {
    }

    public record Meta(
            int page,
            int limit,
            long total
    ) {
    }

    public record PageResponse(
            List<EventListResponse> data,
            Meta meta
    ) {
    }
}
