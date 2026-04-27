package com.example.opentriage.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class HuggingFaceResult {

    @JsonProperty("label")
    private String label;

    @JsonProperty("score")
    private Double score;

    // For text-classification, HF returns List<List<HuggingFaceResult>> or List<HuggingFaceResult>
    // We handle both via the service layer.
}
