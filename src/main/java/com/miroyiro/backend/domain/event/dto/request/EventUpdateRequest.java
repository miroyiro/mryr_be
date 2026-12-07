package com.miroyiro.backend.domain.event.dto.request;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.HashSet;
import java.util.Set;

public class EventUpdateRequest {

    private final Set<String> providedFields = new HashSet<>();

    @Size(max = 200)
    @Pattern(regexp = "(?s).*\\S.*")
    private String title;

    @Size(max = 200)
    private String venue;

    @Size(max = 255)
    private String address;

    @Size(max = 50)
    private String city;

    @DecimalMin("-90.0")
    @DecimalMax("90.0")
    @Digits(integer = 3, fraction = 6)
    private BigDecimal lat;

    @DecimalMin("-180.0")
    @DecimalMax("180.0")
    @Digits(integer = 3, fraction = 6)
    private BigDecimal lng;

    private OffsetDateTime startAt;

    private OffsetDateTime endAt;

    @Pattern(regexp = "upcoming|ongoing|ended|canceled")
    private String status;

    @Size(max = 500)
    @Pattern(regexp = "(?s).*\\S.*")
    private String sourceUrl;

    @JsonSetter(value = "title", nulls = Nulls.FAIL)
    public void setTitle(String title) {
        this.title = title;
        providedFields.add("title");
    }

    @JsonSetter(value = "venue", nulls = Nulls.SET)
    public void setVenue(String venue) {
        this.venue = venue;
        providedFields.add("venue");
    }

    @JsonSetter(value = "address", nulls = Nulls.SET)
    public void setAddress(String address) {
        this.address = address;
        providedFields.add("address");
    }

    @JsonSetter(value = "city", nulls = Nulls.SET)
    public void setCity(String city) {
        this.city = city;
        providedFields.add("city");
    }

    @JsonSetter(value = "lat", nulls = Nulls.SET)
    public void setLat(BigDecimal lat) {
        this.lat = lat;
        providedFields.add("lat");
    }

    @JsonSetter(value = "lng", nulls = Nulls.SET)
    public void setLng(BigDecimal lng) {
        this.lng = lng;
        providedFields.add("lng");
    }

    @JsonSetter(value = "start_at", nulls = Nulls.FAIL)
    public void setStartAt(OffsetDateTime startAt) {
        this.startAt = startAt;
        providedFields.add("start_at");
    }

    @JsonSetter(value = "end_at", nulls = Nulls.SET)
    public void setEndAt(OffsetDateTime endAt) {
        this.endAt = endAt;
        providedFields.add("end_at");
    }

    @JsonSetter(value = "status", nulls = Nulls.FAIL)
    public void setStatus(String status) {
        this.status = status;
        providedFields.add("status");
    }

    @JsonSetter(value = "source_url", nulls = Nulls.FAIL)
    public void setSourceUrl(String sourceUrl) {
        this.sourceUrl = sourceUrl;
        providedFields.add("source_url");
    }

    public boolean hasField(String field) {
        return providedFields.contains(field);
    }

    public boolean isEmpty() {
        return providedFields.isEmpty();
    }

    public String title() {
        return title;
    }

    public String venue() {
        return venue;
    }

    public String address() {
        return address;
    }

    public String city() {
        return city;
    }

    public BigDecimal lat() {
        return lat;
    }

    public BigDecimal lng() {
        return lng;
    }

    public OffsetDateTime startAt() {
        return startAt;
    }

    public OffsetDateTime endAt() {
        return endAt;
    }

    public String status() {
        return status;
    }

    public String sourceUrl() {
        return sourceUrl;
    }
}
