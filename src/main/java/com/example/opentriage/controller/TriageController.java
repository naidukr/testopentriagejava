package com.example.opentriage.controller;

import com.example.opentriage.model.HuggingFaceResult;
import com.example.opentriage.model.TriageRequest;
import com.example.opentriage.model.TriageResponse;
import com.example.opentriage.service.TriageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Locale;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/triage")
@Tag(name = "OpenTriage", description = "Disaster ticket triage API powered by naidukr/opentriage (Phi-2 distilled model)")
public class TriageController {

    private final TriageService triageService;

    @Value("${huggingface.model:naidukr/opentriage}")
    private String modelName;

    public TriageController(TriageService triageService) {
        this.triageService = triageService;
    }

    /**
     * POST /api/triage
     * Sends the provided text to the naidukr/opentriage model and returns classified labels.
     */
    @Operation(
        summary = "Triage a disaster ticket",
        description = "Classifies a disaster ticket text into severity, priority, category and routes to the appropriate department."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Triage result returned successfully",
            content = @Content(schema = @Schema(implementation = TriageResponse.class))),
        @ApiResponse(responseCode = "400", description = "Request ticket is missing or blank")
    })
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
        description = "Disaster ticket text to classify",
        required = true,
        content = @Content(
            mediaType = "application/json",
            schema = @Schema(implementation = TriageRequest.class),
            examples = {
                @ExampleObject(
                    name = "Hurricane",
                    summary = "Category 4 hurricane emergency",
                    value = "{\"ticket\":\"Category 4 hurricane approaching coast with 150 mph winds. Coastal evacuation required immediately. Multiple injuries reported in beachfront areas.\",\"metadata\":{\"location\":\"Coastal Region\",\"timestamp\":\"2026-04-18 10:00\",\"reporter_type\":\"citizen\",\"disaster_type\":\"hurricane\"}}"
                ),
                @ExampleObject(
                    name = "Earthquake",
                    summary = "Major earthquake structural damage",
                    value = "{\"ticket\":\"Earthquake damaged water mains. No water pressure, potential contamination concerns.\",\"metadata\":{\"location\":\"Downtown District\",\"timestamp\":\"2026-04-18 08:22\",\"reporter_type\":\"first_responder\",\"disaster_type\":\"earthquake\"}}"
                ),
                @ExampleObject(
                    name = "Wildfire",
                    summary = "Fast-moving wildfire",
                    value = "{\"ticket\":\"Wildfire spreading rapidly through residential neighborhoods. 500 homes at risk. Roads blocked. Emergency evacuation ordered for zones A through D.\",\"metadata\":{\"location\":\"North Ridge\",\"timestamp\":\"2026-04-18 14:10\",\"reporter_type\":\"emergency_coordinator\",\"disaster_type\":\"wildfire\"}}"
                ),
                @ExampleObject(
                    name = "Flood",
                    summary = "Flash flood rescue needed",
                    value = "{\"ticket\":\"Flash flood warning issued. River overflowing banks. Several families stranded on rooftops. Emergency rescue boats requested immediately.\",\"metadata\":{\"location\":\"Riverside Blocks B-C\",\"timestamp\":\"2026-04-18 06:45\",\"reporter_type\":\"first_responder\",\"disaster_type\":\"flood\"}}"
                ),
                @ExampleObject(
                    name = "Chemical Spill",
                    summary = "Industrial chemical spill",
                    value = "{\"ticket\":\"Chemical plant explosion with toxic gas release. 1 mile evacuation radius required. Multiple workers exposed. Hazmat teams and medical support needed urgently.\",\"metadata\":{\"location\":\"Industrial Zone 7\",\"timestamp\":\"2026-04-18 11:32\",\"reporter_type\":\"plant_safety_officer\",\"disaster_type\":\"chemical_spill\"}}"
                )
            }
        )
    )
    @PostMapping
    public ResponseEntity<TriageResponse> triage(@RequestBody TriageRequest request) {
        if (request.getTicket() == null || request.getTicket().isBlank()) {
            return ResponseEntity.badRequest().build();
        }

        List<HuggingFaceResult> results = triageService.triage(request.getTicket());
        HuggingFaceResult top = results.isEmpty() ? new HuggingFaceResult("unknown", 0.0) : results.get(0);
        String category = resolveCategory(request.getTicket(), request.getMetadata());
        String severity = resolveSeverity(top.getScore(), request.getTicket());
        String priority = resolvePriority(severity);

        TriageResponse response = new TriageResponse();
        response.setSeverity(severity);
        response.setPriority(priority);
        response.setCategory(category);
        response.setAssignedDepartment(resolveDepartment(category));
        response.setEstimatedResponseTime(resolveResponseTime(priority));
        response.setEscalationRequired("CRITICAL".equals(severity) || "HIGH".equals(severity));
        response.setImmediateActions(defaultImmediateActions(category));
        response.setResourceNeeds(defaultResourceNeeds(category));
        response.setConfidenceScore(top.getScore());

        return ResponseEntity.ok(response);
    }

    private String resolveSeverity(Double score, String ticket) {
        String normalized = ticket == null ? "" : ticket.toLowerCase(Locale.ROOT);
        if (normalized.contains("collapsed") || normalized.contains("multiple injuries") || normalized.contains("toxic") || normalized.contains("trapped")) {
            return "HIGH";
        }
        double safeScore = score == null ? 0.0 : score;
        if (safeScore >= 0.90) {
            return "HIGH";
        }
        if (safeScore >= 0.70) {
            return "MEDIUM";
        }
        return "LOW";
    }

    private String resolvePriority(String severity) {
        return switch (severity) {
            case "CRITICAL" -> "IMMEDIATE";
            case "HIGH" -> "URGENT";
            case "MEDIUM" -> "PRIORITY";
            default -> "NORMAL";
        };
    }

    private String resolveCategory(String ticket, Map<String, String> metadata) {
        if (metadata != null && metadata.get("disaster_type") != null && !metadata.get("disaster_type").isBlank()) {
            return metadata.get("disaster_type").toLowerCase(Locale.ROOT);
        }
        String normalized = ticket == null ? "" : ticket.toLowerCase(Locale.ROOT);
        if (normalized.contains("earthquake")) return "earthquake";
        if (normalized.contains("hurricane")) return "hurricane";
        if (normalized.contains("wildfire")) return "wildfire";
        if (normalized.contains("flood")) return "flood";
        if (normalized.contains("chemical")) return "chemical_spill";
        return "incident";
    }

    private String resolveDepartment(String category) {
        return switch (category) {
            case "chemical_spill" -> "Hazmat Response";
            case "flood" -> "Water Rescue Unit";
            default -> "Emergency Response";
        };
    }

    private String resolveResponseTime(String priority) {
        return switch (priority) {
            case "IMMEDIATE" -> "0-5 minutes";
            case "URGENT" -> "5-15 minutes";
            case "PRIORITY" -> "15-30 minutes";
            default -> "30-60 minutes";
        };
    }

    private List<String> defaultImmediateActions(String category) {
        List<String> actions = new ArrayList<>();
        actions.add("Assess situation");
        actions.add("Coordinate response");
        if ("chemical_spill".equals(category)) {
            actions.add("Establish safety perimeter");
        }
        return actions;
    }

    private List<String> defaultResourceNeeds(String category) {
        List<String> resources = new ArrayList<>();
        resources.add("First responders");
        resources.add("Equipment");
        if ("flood".equals(category)) {
            resources.add("Rescue boats");
        }
        return resources;
    }

    /**
    * GET /api/triage/health
    * Simple health check endpoint.
    */
    @Operation(summary = "Health check", description = "Returns the current status of the triage service and the model in use.")
    @ApiResponse(responseCode = "200", description = "Service is healthy")
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Triage service is running. Model: " + modelName);
    }
}
