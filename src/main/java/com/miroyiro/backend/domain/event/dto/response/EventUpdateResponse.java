package com.miroyiro.backend.domain.event.dto.response;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

import java.time.OffsetDateTime;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record EventUpdateResponse(

        Long id,
        OffsetDateTime updatedAt

) {
}
