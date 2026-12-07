package com.miroyiro.backend.domain.event.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@JsonInclude(JsonInclude.Include.ALWAYS)
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record EventDetailResponse(

        Long id,
        String category,
        String type,
        String title,
        EventListResponse.ArtistInfo artist,
        EventListResponse.AnimeInfo anime,
        String venue,
        String address,
        String city,
        String country,
        BigDecimal lat,
        BigDecimal lng,
        OffsetDateTime startAt,
        OffsetDateTime endAt,

        @JsonProperty("is_all_day")
        boolean allDay,

        String status,

        @JsonProperty("is_international")
        boolean international,

        Boolean reservationRequired,
        String posterUrl,
        String description,
        String priceInfo,
        String ticketUrl,
        String source,
        String sourceUrl,
        Long calendarId

) {

    public record DetailResponse(
            EventDetailResponse data
    ) {
    }
}
