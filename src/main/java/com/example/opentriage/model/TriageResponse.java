package com.example.opentriage.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Structured triage result")
public class TriageResponse {

    @Schema(description = "Severity level", example = "HIGH")
    private String severity;

    @Schema(description = "Priority level", example = "URGENT")
    private String priority;

    @Schema(description = "Detected disaster category", example = "earthquake")
    private String category;

    @JsonProperty("assigned_department")
    @Schema(description = "Assigned response department", example = "Emergency Response")
    private String assignedDepartment;

    @JsonProperty("estimated_response_time")
    @Schema(description = "Estimated response time", example = "5-15 minutes")
    private String estimatedResponseTime;

    @JsonProperty("escalation_required")
    @Schema(description = "Whether escalation is required", example = "false")
    private boolean escalationRequired;

    @JsonProperty("immediate_actions")
    @Schema(description = "Immediate actions to perform")
    private List<String> immediateActions;

    @JsonProperty("resource_needs")
    @Schema(description = "Resources needed for incident response")
    private List<String> resourceNeeds;

    @JsonProperty("confidence_score")
    @Schema(description = "Confidence score for the triage decision", example = "0.85")
    private Double confidenceScore;
}
