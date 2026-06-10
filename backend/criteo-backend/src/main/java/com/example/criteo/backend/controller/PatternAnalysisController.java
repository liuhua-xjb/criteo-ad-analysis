package com.example.criteo.backend.controller;

import com.example.criteo.backend.dto.AnomalyClickPatternDto;
import com.example.criteo.backend.dto.ApiResponse;
import com.example.criteo.backend.dto.FeatureCombinationCtrDto;
import com.example.criteo.backend.service.PatternAnalysisService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class PatternAnalysisController {

    private final PatternAnalysisService patternAnalysisService;

    public PatternAnalysisController(PatternAnalysisService patternAnalysisService) {
        this.patternAnalysisService = patternAnalysisService;
    }

    @GetMapping("/feature-combinations")
    public ApiResponse<List<FeatureCombinationCtrDto>> featureCombinations() {
        return ApiResponse.success(patternAnalysisService.getFeatureCombinations());
    }

    @GetMapping("/anomaly-patterns")
    public ApiResponse<List<AnomalyClickPatternDto>> anomalyPatterns() {
        return ApiResponse.success(patternAnalysisService.getAnomalyPatterns());
    }
}
