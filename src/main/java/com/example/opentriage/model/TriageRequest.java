package com.example.opentriage.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Triage request containing a disaster ticket and contextual metadata")
public class TriageRequest {

    @Schema(
        description = "The disaster ticket text to triage",
        example = "Earthquake damaged water mains. No water pressure, potential contamination concerns."
    )
    private String ticket;

    @Schema(
        description = "Additional metadata used to enrich triage context",
        example = "{\"location\":\"Downtown District\",\"timestamp\":\"2026-04-18 08:22\",\"reporter_type\":\"first_responder\",\"disaster_type\":\"earthquake\"}"
    )
    private Map<String, String> metadata;
}
