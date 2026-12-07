package com.miroyiro.backend.domain.event.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record EventCreateRequest(

        @NotBlank
        @Pattern(regexp = "jpop|anime")
        String category,

        @NotBlank
        @Pattern(regexp = "concert|popup|collabo_cafe|fair|exhibition|release|etc")
        String type,

        @NotBlank
        @Size(max = 200)
        String title,

        @Positive
        Long artistId,

        @Positive
        Long animeId,

        @NotBlank
        @Size(max = 200)
        String venue,

        @Size(max = 255)
        String address,

        @Size(max = 50)
        String city,

        @DecimalMin("-90.0")
        @DecimalMax("90.0")
        @Digits(integer = 3, fraction = 6)
        BigDecimal lat,

        @DecimalMin("-180.0")
        @DecimalMax("180.0")
        @Digits(integer = 3, fraction = 6)
        BigDecimal lng,

        @NotNull
        OffsetDateTime startAt,

        OffsetDateTime endAt,

        @NotNull
        @JsonProperty("is_all_day")
        Boolean allDay,

        Boolean reservationRequired,

        @Size(max = 500)
        String posterUrl,

        @Size(max = 500)
        String ticketUrl,

        @NotBlank
        @Size(max = 500)
        String sourceUrl,

        @Positive
        Long processedItemId

) {
}
